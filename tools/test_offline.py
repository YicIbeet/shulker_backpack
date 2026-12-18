#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""Offline self-check for shulker_backpack 1.0.0 (1.18.2 / Forge 40.3.11).

Usage: python -X utf8 tools\\test_offline.py
Does not launch the game. If the jar has not been built, the jar checks are skipped.
"""
from __future__ import annotations

import hashlib
import json
import re
import struct
import sys
import zipfile
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src" / "main" / "java" / "org" / "ibeet" / "shulkerbackpack"
RES = ROOT / "src" / "main" / "resources"

PASSES = 0
FAILS: list[str] = []


def check(name: str, condition: bool, detail: str = "") -> None:
    global PASSES
    if condition:
        PASSES += 1
        print(f"[PASS] {name}")
    else:
        FAILS.append(name + (f" ({detail})" if detail else ""))
        print(f"[FAIL] {name}" + (f" ({detail})" if detail else ""))


def text(rel: str) -> str:
    return (ROOT / rel).read_text(encoding="utf-8", errors="replace")


def res_text(rel: str) -> str:
    return text("src/main/resources/" + rel)


def png_size(path: Path) -> tuple[int, int]:
    with path.open("rb") as fh:
        data = fh.read(24)
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        return 0, 0
    width, height = struct.unpack(">II", data[16:24])
    return width, height


def png_luma_mean(path: Path) -> float:
    """Mean Rec. 709 luminance of the non-transparent pixels of an 8-bit RGBA PNG."""
    data = path.read_bytes()
    pos = 8
    width = height = bit_depth = color_type = interlace = 0
    idat = bytearray()
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos + 4])[0]
        chunk_type = data[pos + 4:pos + 8]
        chunk = data[pos + 8:pos + 8 + length]
        if chunk_type == b"IHDR":
            width, height, bit_depth, color_type, _, _, interlace = struct.unpack(">IIBBBBB", chunk)
        elif chunk_type == b"IDAT":
            idat.extend(chunk)
        pos += 12 + length
    if (bit_depth, color_type, interlace) != (8, 6, 0):
        return 0.0

    raw = zlib.decompress(bytes(idat))
    bpp = 4
    stride = width * bpp
    previous = bytearray(stride)
    total = 0.0
    count = 0
    offset = 0
    for _ in range(height):
        filter_type = raw[offset]
        offset += 1
        line = bytearray(raw[offset:offset + stride])
        offset += stride
        for x in range(stride):
            left = line[x - bpp] if x >= bpp else 0
            up = previous[x]
            up_left = previous[x - bpp] if x >= bpp else 0
            if filter_type == 1:
                line[x] = (line[x] + left) & 0xFF
            elif filter_type == 2:
                line[x] = (line[x] + up) & 0xFF
            elif filter_type == 3:
                line[x] = (line[x] + ((left + up) // 2)) & 0xFF
            elif filter_type == 4:
                p = left + up - up_left
                pa, pb, pc = abs(p - left), abs(p - up), abs(p - up_left)
                predictor = left if pa <= pb and pa <= pc else (up if pb <= pc else up_left)
                line[x] = (line[x] + predictor) & 0xFF
        for x in range(0, stride, bpp):
            red, green, blue, alpha = line[x], line[x + 1], line[x + 2], line[x + 3]
            if alpha:
                total += 0.2126 * red + 0.7152 * green + 0.0722 * blue
                count += 1
        previous = line
    return total / count if count else 0.0


def main() -> int:
    props = text("gradle.properties")
    build_gradle = text("build.gradle")
    settings = text("settings.gradle")
    toml = text("src/main/resources/META-INF/mods.toml")
    mixins = json.loads(text("src/main/resources/shulker_backpack.mixins.json"))
    entry = text("src/main/java/org/ibeet/shulkerbackpack/ShulkerBackpackAddon.java")
    content = text("src/main/java/org/ibeet/shulkerbackpack/ModContent.java")
    metadata = text("src/main/java/org/ibeet/shulkerbackpack/ShulkerBackpackMetadata.java")
    tile_mixin = text("src/main/java/org/ibeet/shulkerbackpack/mixin/BackpackTileTypeMixin.java")
    model_manager_mixin = text("src/main/java/org/ibeet/shulkerbackpack/mixin/BackpackModelManagerMixin.java")
    block_class = text("src/main/java/org/ibeet/shulkerbackpack/ShulkerBackpackBlock.java")
    colors = text("src/main/java/org/ibeet/shulkerbackpack/ShulkerBackpackColors.java")
    wrapper_color_mixin = text("src/main/java/org/ibeet/shulkerbackpack/mixin/BackpackWrapperColorMixin.java")
    curios_item_compat = text("src/main/java/org/ibeet/shulkerbackpack/compat/CuriosItemCompat.java")
    curios_client_compat = text("src/main/java/org/ibeet/shulkerbackpack/client/CuriosClientCompat.java")
    base_model = text("src/main/java/org/ibeet/shulkerbackpack/client/ThreeLayerBackpackModel.java")
    render_model = text("src/main/java/org/ibeet/shulkerbackpack/client/ShulkerBackpackModel.java")
    large_render_model = text("src/main/java/org/ibeet/shulkerbackpack/client/LargeShulkerBackpackModel.java")
    client = text("src/main/java/org/ibeet/shulkerbackpack/client/ClientSetup.java")
    all_java = "\n".join(p.read_text(encoding="utf-8", errors="replace") for p in SRC.rglob("*.java"))

    mod_id = re.search(r"^mod_id=(.+)$", props, re.M).group(1).strip()
    mod_name = re.search(r"^mod_name=(.+)$", props, re.M).group(1).strip()
    mod_group = re.search(r"^mod_group_id=(.+)$", props, re.M).group(1).strip()
    mod_version = re.search(r"^mod_version=(.+)$", props, re.M).group(1).strip()
    java_version = re.search(r'MOD_VERSION = "([^"]+)"', metadata).group(1)

    # --- identity / versions -------------------------------------------------
    check("01 mod_id = shulker_backpack 且与目录名一致",
          mod_id == "shulker_backpack" and mod_id == ROOT.name, f"{mod_id} / {ROOT.name}")
    check("02 英文显示名 = Sophisticated Backpacks: Shulker Backpack Addon",
          mod_name == "Sophisticated Backpacks: Shulker Backpack Addon", mod_name)
    check("03 包名 / gradle group = org.ibeet.shulkerbackpack",
          mod_group == "org.ibeet.shulkerbackpack"
          and "package org.ibeet.shulkerbackpack;" in entry, mod_group)
    check("04 版本三处一致（1.0.0）",
          mod_version == "1.0.0" and java_version == mod_version, f"{mod_version}/{java_version}")
    check("05 settings.gradle 工程名 = shulker_backpack",
          "rootProject.name = 'shulker_backpack'" in settings)
    check("06 构建基线：ForgeGradle 6 / Java 17 / Forge 40.3.11 / 1.18.2",
          "net.minecraftforge.gradle" in build_gradle
          and "JavaLanguageVersion.of(17)" in build_gradle
          and "minecraft_version=1.18.2" in props
          and "forge_version=40.3.11" in props)
    check("07 编译依赖精妙背包 3.20.3.1063 / 精妙核心 0.6.4.604 / 可选 Curios 5.0.9.2",
          "sophisticated-backpacks:1.18.2-3.20.3.1063" in build_gradle
          and "sophisticated-core:1.18.2-0.6.4.604" in build_gradle
          and "compileOnly fg.deobf(\"maven.modrinth:curios:1.18.2-5.0.9.2\")" in build_gradle
          and "api.modrinth.com/maven" in build_gradle)
    check("08 jar MANIFEST 登记 MixinConfigs",
          "'MixinConfigs': 'shulker_backpack.mixins.json'" in build_gradle)
    check("09 mods.toml 的 modId / displayName / version / license 使用占位符",
          'modId="${mod_id}"' in toml
          and 'displayName="${mod_name}"' in toml
          and 'version="${mod_version}"' in toml
          and 'license="${mod_license}"' in toml)
    check("10 mods.toml 必需依赖精妙背包与精妙核心；Curios 为可选",
          'modId="sophisticatedbackpacks"' in toml
          and 'modId="sophisticatedcore"' in toml
          and 'versionRange="[1.18.2-3.20.3.1063,)"' in toml
          and 'modId="curios"' in toml
          and 'mandatory=false' in toml
          and 'versionRange="[1.18.2-5.0.9.2,)"' in toml
          and 'side="BOTH"' in toml)
    check("11 许可证为 GPL-3.0-only 且有 LICENSE",
          "mod_license=GPL-3.0-only" in props
          and (ROOT / "LICENSE").exists()
          and "GNU GENERAL PUBLIC LICENSE" in (ROOT / "LICENSE").read_text(encoding="utf-8", errors="replace"))

    # --- code / registration -------------------------------------------------
    check("12 入口类注册 BLOCKS / ITEMS 的 DeferredRegister；物品身份判断集中在 ModContent",
          "ModContent.BLOCKS.register(modBus)" in entry
          and "ModContent.ITEMS.register(modBus)" in entry
          and "FMLJavaModLoadingContext" in entry
          and "public static boolean isShulkerBackpack(Item item)" in content
          and "public static boolean isShulkerBackpack(ItemStack stack)" in content)
    check("13 两个潜影背包共用带形状参数的自定义方块子类；两个物品均防火",
          content.count("new ShulkerBackpackBlock(12000.0F") == 2
          and content.count("Block.box(4.0D, 0.0D, 5.0D, 12.0D, 10.0D, 12.0D)") == 1
          and content.count("Block.box(3.0D, 0.0D, 4.0D, 13.0D, 13.0D, 12.0D)") == 1
          and content.count("Item.Properties::fireResistant") == 2
          and content.count("new BackpackItem(") == 2
          and "class ShulkerBackpackBlock extends BackpackBlock" in block_class
          and "RotatedShapes" in block_class
          and "VoxelShape shape" in block_class
          and "getShape" in block_class and "getCollisionShape" in block_class
          and not (SRC / "LargeShulkerBackpackBlock.java").exists())
    check("14 潜影背包 = 45 格 / 4 升级槽",
          "() -> 45" in content and "() -> 4" in content
          and "SHULKER_BACKPACK_BLOCK::get" in content)
    check("15 大潜影背包 = 72 格 / 6 升级槽",
          "() -> 72" in content and "() -> 6" in content
          and "LARGE_SHULKER_BACKPACK_BLOCK::get" in content)
    check("16 两个物品 / 方块各自注册，路径正确",
          'BLOCKS.register("shulker_backpack"' in content
          and 'BLOCKS.register("large_shulker_backpack"' in content
          and 'ITEMS.register("shulker_backpack"' in content
          and 'ITEMS.register("large_shulker_backpack"' in content)
    check("17 方块实体类型 mixin：两个方块都追加，且仍是双名 / index 1",
          "@Mixin(ModBlocks.class)" in tile_mixin
          and 'method = "lambda$static$1"' in tile_mixin
          and "index = 1" in tile_mixin
          and "SHULKER_BACKPACK_BLOCK.get()" in tile_mixin
          and "LARGE_SHULKER_BACKPACK_BLOCK.get()" in tile_mixin
          and "blocks.length + 2" in tile_mixin
          and "BlockEntityType$Builder;of(" in tile_mixin
          and "BlockEntityType$Builder;m_155273_(" in tile_mixin
          and tile_mixin.count("remap = false") >= 2
          and tile_mixin.count("require = 0") >= 2)
    check("18 12 列 / 行数 mixin 源文件已删除",
          not (SRC / "mixin/BackpackWrapperMixin.java").exists()
          and not (SRC / "mixin/StorageScreenBaseMixin.java").exists())
    check("19 使用精妙背包默认 9 列：源码不再包含行数 / 背景覆盖",
          "getNumberOfSlotRows" not in all_java
          and "updateDimensionsAndSlotPositions" not in all_java
          and "Math.max(actual, 82)" not in all_java)
    check("20 旧的客户端模型表 mixin 已删除且不在 mixin 配置中",
          not (SRC / "mixin/BackpackModelMixin.java").exists()
          and "BackpackModelMixin" not in mixins.get("client", [])
          and "getBackpackItems" not in all_java)
    check("21 mixin / Curios / 背上模型配置",
          mixins.get("required") is True
          and mixins.get("compatibilityLevel") == "JAVA_17"
          and mixins.get("mixins") == ["BackpackTileTypeMixin", "BackpackWrapperColorMixin"]
          and mixins.get("client") == ["BackpackModelManagerMixin"]
          and "@Mixin(BackpackWrapper.class)" in wrapper_color_mixin
          and 'method = "getMainColor"' in wrapper_color_mixin
          and 'method = "getAccentColor"' in wrapper_color_mixin
          and "ModContent.isShulkerBackpack" in wrapper_color_mixin
          and "DEFAULT_MAIN_COLOR = 0xD091D0" in colors
          and "DEFAULT_ACCENT_COLOR = 0xD091D0" in colors
          and "@Mixin(BackpackModelManager.class)" in model_manager_mixin
          and 'method = "getBackpackModel"' in model_manager_mixin
          and "ModContent.isShulkerBackpack" in model_manager_mixin
          and "if (backpackItem == ModContent.SHULKER_BACKPACK.get())" in model_manager_mixin
          and "ShulkerBackpackModel.getInstance()" in model_manager_mixin
          and "LargeShulkerBackpackModel.getInstance()" in model_manager_mixin
          and "class ShulkerBackpackModel extends ThreeLayerBackpackModel" in render_model
          and "addMainRotatedParts" in render_model
          and "addAccentRotatedParts" in render_model
          and "PartPose.offsetAndRotation" in render_model
          and ".texOffs(0, 13)" in render_model
          and "class LargeShulkerBackpackModel extends ThreeLayerBackpackModel" in large_render_model
          and "addMainRotatedParts" in large_render_model
          and "PartPose.offsetAndRotation" in large_render_model
          and ".texOffs(0, 0)" in large_render_model
          and "RenderType.entityCutoutNoCull" in base_model
          and "translateRotateAndScale" in base_model
          and "EntityModel<L>" in base_model
          and "CuriosCapability.ITEM" in curios_item_compat
          and "AttachCapabilitiesEvent<ItemStack>" in curios_item_compat
          and "ModContent.isShulkerBackpack" in curios_item_compat
          and "ForgeRegistries.ITEMS.getKey" in curios_item_compat
          and 'itemId.getPath() + "_curios"' in curios_item_compat
          and curios_client_compat.count("CuriosRendererRegistry.register") == 2
          and "BackpackCurioRenderer::new" in curios_client_compat
          and 'ModList.get().isLoaded("curios")' in entry
          and "CuriosItemCompat.register()" in entry
          and 'ModList.get().isLoaded("curios")' in client
          and "CuriosClientCompat.registerRenderers()" in client)
    check("22 颜色处理器（紫色缺省）+ cutout 渲染层",
          "ColorHandlerEvent.Item" in client
          and "ColorHandlerEvent.Block" in client
          and "ModContent.SHULKER_BACKPACK.get(), ModContent.LARGE_SHULKER_BACKPACK.get()" in client
          and "ModContent.SHULKER_BACKPACK_BLOCK.get(), ModContent.LARGE_SHULKER_BACKPACK_BLOCK.get()" in client
          and "getMainColor()" in client and "getAccentColor()" in client
          and "ShulkerBackpackColors.DEFAULT_MAIN_COLOR" in client
          and "ShulkerBackpackColors.DEFAULT_ACCENT_COLOR" in client
          and "FMLClientSetupEvent" in client
          and client.count("ItemBlockRenderTypes.setRenderLayer") == 2
          and "RenderType.cutout()" in client)

    # --- assets --------------------------------------------------------------
    expected_assets = {
        "shulker_backpack": ("Shulker Backpack", "潜影背包"),
        "large_shulker_backpack": ("Large Shulker Backpack", "大潜影背包"),
    }
    for item_id, (en_name, zh_name) in expected_assets.items():
        blockstate = json.loads(res_text(f"assets/shulker_backpack/blockstates/{item_id}.json"))
        block_model = json.loads(res_text(f"assets/shulker_backpack/models/block/{item_id}.json"))
        item_model = json.loads(res_text(f"assets/shulker_backpack/models/item/{item_id}.json"))
        en_us = json.loads(res_text("assets/shulker_backpack/lang/en_us.json"))
        zh_cn = json.loads(res_text("assets/shulker_backpack/lang/zh_cn.json"))
        clips = ROOT / "src/main/resources/assets/shulker_backpack/textures/block" / f"{item_id}_clips.png"
        check(f"23-{item_id} blockstate 四向 facing",
              set(blockstate.get("variants", {})) == {"facing=north", "facing=south", "facing=west", "facing=east"})
        if item_id == "shulker_backpack":
            elements = block_model.get("elements", [])
            faces = [face for element in elements for face in element.get("faces", {}).values()]
            check("24-shulker_backpack 19 元素三层贴图 + tintindex + 新朝向",
                  "loader" not in block_model
                  and block_model.get("texture_size") == [64, 64]
                  and len(elements) == 19
                  and len(faces) == 114
                  and sum(1 for e in elements if next(iter(e["faces"].values()))["texture"] == "#0") == 12
                  and sum(1 for e in elements if next(iter(e["faces"].values()))["texture"] == "#1") == 6
                  and sum(1 for e in elements if next(iter(e["faces"].values()))["texture"] == "#2") == 1
                  and block_model.get("textures") == {
                      "0": "shulker_backpack:block/shulker_backpack_main",
                      "1": "shulker_backpack:block/shulker_backpack_accent",
                      "2": "shulker_backpack:block/shulker_backpack_no_tint",
                      "particle": "shulker_backpack:block/shulker_backpack_main",
                  }
                  and all(
                      (face.get("texture") == "#0" and face.get("tintindex") == 0)
                      or (face.get("texture") == "#1" and face.get("tintindex") == 1)
                      or (face.get("texture") == "#2" and "tintindex" not in face)
                      for face in faces
                  )
                  and all("rotation" not in element for element in elements)
                  and block_model.get("display", {}).get("gui") == {
                      "rotation": [30, -135, 0],
                      "translation": [0.5, 1.75, 0],
                  }
                  and any(
                      element.get("from") == [4, 3, 6]
                      and element.get("to") == [12, 3, 12]
                      and all(face.get("tintindex") == 0 for face in element.get("faces", {}).values())
                      for element in elements
                  )
                  and any(
                      element.get("from") == [4, 0, 12]
                      and element.get("to") == [12, 7, 12]
                      and element.get("faces", {}).get("south", {}).get("uv") == [0.0, 1.5, 2.0, 3.25]
                      for element in elements
                  )
                  and any(
                      element.get("from") == [4, 0, 6]
                      and element.get("to") == [4, 7, 12]
                      and element.get("faces", {}).get("west", {}).get("uv") == [4.0, 1.5, 5.5, 3.25]
                      for element in elements
                  ))
        else:
            large_elements = block_model.get("elements", [])
            large_faces = [face for element in large_elements for face in element.get("faces", {}).values()]
            check("24-large_shulker_backpack 12 元素三层贴图 + tintindex + 旋转烘焙",
                  "loader" not in block_model
                  and block_model.get("texture_size") == [64, 64]
                  and len(large_elements) == 12
                  and len(large_faces) == 72
                  and sum(1 for e in large_elements if next(iter(e["faces"].values()))["texture"] == "#0") == 7
                  and sum(1 for e in large_elements if next(iter(e["faces"].values()))["texture"] == "#1") == 2
                  and sum(1 for e in large_elements if next(iter(e["faces"].values()))["texture"] == "#2") == 3
                  and block_model.get("textures") == {
                      "0": "shulker_backpack:block/large_shulker_backpack_main",
                      "1": "shulker_backpack:block/large_shulker_backpack_accent",
                      "2": "shulker_backpack:block/large_shulker_backpack_no_tint",
                      "particle": "shulker_backpack:block/large_shulker_backpack_main",
                  }
                  and all(
                      (face.get("texture") == "#0" and face.get("tintindex") == 0)
                      or (face.get("texture") == "#1" and face.get("tintindex") == 1)
                      or (face.get("texture") == "#2" and "tintindex" not in face)
                      for face in large_faces
                  )
                  and all("rotation" not in element for element in large_elements)
                  and block_model.get("display", {}).get("gui") == {
                      "rotation": [30, -135, 0],
                      "translation": [0.5, 1, 0],
                      "scale": [0.9, 0.9, 0.9],
                  }
                  and any(
                      element.get("from") == [5, 7, 6]
                      and element.get("to") == [11, 12, 12]
                      and all(face.get("texture") == "#2" for face in element.get("faces", {}).values())
                      for element in large_elements
                  )
                  and any(
                      element.get("from") == [10, 8, 5]
                      and element.get("to") == [10, 9, 6]
                      and all(face.get("texture") == "#0" for face in element.get("faces", {}).values())
                      for element in large_elements
                  )
                  and any(
                      element.get("from") == [6, 9, 5]
                      and element.get("to") == [10, 9, 6]
                      and all(face.get("texture") == "#0" for face in element.get("faces", {}).values())
                      for element in large_elements
                  ))
        check(f"25-{item_id} 物品模型 parent = 方块模型",
              item_model.get("parent") == f"shulker_backpack:block/{item_id}")
        check(f"26-{item_id} 中英文语言键",
              en_us.get(f"item.shulker_backpack.{item_id}") == en_name
              and zh_cn.get(f"item.shulker_backpack.{item_id}") == zh_name
              and zh_cn.get(f"block.shulker_backpack.{item_id}") == zh_name)
        if item_id == "shulker_backpack":
            layer_pngs = [
                ROOT / f"src/main/resources/assets/shulker_backpack/textures/block/{name}.png"
                for name in ("shulker_backpack_main", "shulker_backpack_accent", "shulker_backpack_no_tint")
            ]
            check("27-shulker_backpack 三层贴图 64x64 + main / accent（亮度 124）/ no_tint",
                  all(path.exists() and png_size(path) == (64, 64) for path in layer_pngs)
                  and hashlib.sha256(layer_pngs[0].read_bytes()).hexdigest()
                  == "dffa699b9a6cc2bb11fc269a79a86d7f2583bcb6472f2470cd9c65be4ad30bbd"
                  and hashlib.sha256(layer_pngs[1].read_bytes()).hexdigest()
                  == "8338bfa299371d47ed5f075503b9ed9ac19686f4a6617365ae98ef8f893812d1"
                  and hashlib.sha256(layer_pngs[2].read_bytes()).hexdigest()
                  == "0d470c7f4642f26bf3a8e2055a0b39be77d7849a2c5f2c1ebffe84efa19fe1ce"
                  and abs(png_luma_mean(layer_pngs[1]) - 124.0) <= 1.0)
        else:
            large_layer_pngs = [
                ROOT / f"src/main/resources/assets/shulker_backpack/textures/block/{name}.png"
                for name in ("large_shulker_backpack_main", "large_shulker_backpack_accent",
                             "large_shulker_backpack_no_tint")
            ]
            small_accent = ROOT / "src/main/resources/assets/shulker_backpack/textures/block/shulker_backpack_accent.png"
            check("27-large_shulker_backpack 三层贴图 64x64 + 新 main / accent（亮度 124）/ no_tint；accent 与小号同亮度",
                  all(path.exists() and png_size(path) == (64, 64) for path in large_layer_pngs)
                  and hashlib.sha256(large_layer_pngs[0].read_bytes()).hexdigest()
                  == "37330bdc20e05700b677a9c87e2de4864c34731d03c1803b335f0acc6477a8ef"
                  and hashlib.sha256(large_layer_pngs[1].read_bytes()).hexdigest()
                  == "2f76b567c9aa119df5c1282a325a78540ef9ff2acdb3a4258cf393453df64faf"
                  and hashlib.sha256(large_layer_pngs[2].read_bytes()).hexdigest()
                  == "d007510466028a4a92d90caea154ced0fc6bbb4b4e696817d74cb2e0d65abe5f"
                  and abs(png_luma_mean(large_layer_pngs[1]) - 124.0) <= 1.0
                  and abs(png_luma_mean(large_layer_pngs[1]) - png_luma_mean(small_accent)) <= 1.0
                  and not clips.exists()
                  and not clips.with_suffix(".png.mcmeta").exists())

    # --- recipes / data ------------------------------------------------------
    small_recipe = json.loads(res_text("data/shulker_backpack/recipes/shulker_backpack.json"))
    large_recipe = json.loads(res_text("data/shulker_backpack/recipes/large_shulker_backpack.json"))
    small_loot = json.loads(res_text("data/shulker_backpack/loot_tables/blocks/shulker_backpack.json"))
    large_loot = json.loads(res_text("data/shulker_backpack/loot_tables/blocks/large_shulker_backpack.json"))
    small_adv = json.loads(res_text("data/shulker_backpack/advancements/recipes/shulker_backpack.json"))
    large_adv = json.loads(res_text("data/shulker_backpack/advancements/recipes/large_shulker_backpack.json"))
    curios = json.loads(res_text("data/curios/tags/items/back.json"))
    carryon = json.loads(res_text("data/carryon/tags/blocks/block_blacklist.json"))
    check("28 潜影背包配方：上/下潜影壳、中间 3 皮革",
          small_recipe.get("type") == "sophisticatedbackpacks:backpack_upgrade"
          and small_recipe.get("pattern") == [" S ", "LLL", " S "]
          and small_recipe.get("key", {}).get("S", {}).get("item") == "minecraft:shulker_shell"
          and small_recipe.get("key", {}).get("L", {}).get("item") == "minecraft:leather"
          and small_recipe.get("result", {}).get("item") == "shulker_backpack:shulker_backpack")
    check("29 大潜影背包配方：8 潜影壳 + 1 潜影背包",
          large_recipe.get("type") == "sophisticatedbackpacks:backpack_upgrade"
          and large_recipe.get("pattern") == ["SSS", "SBS", "SSS"]
          and large_recipe.get("key", {}).get("S", {}).get("item") == "minecraft:shulker_shell"
          and large_recipe.get("key", {}).get("B", {}).get("item") == "shulker_backpack:shulker_backpack"
          and large_recipe.get("result", {}).get("item") == "shulker_backpack:large_shulker_backpack")
    check("30 两张掉落表都保留背包数据（copy_backpack_data）",
          small_loot.get("pools", [{}])[0].get("entries", [{}])[0].get("name") == "shulker_backpack:shulker_backpack"
          and large_loot.get("pools", [{}])[0].get("entries", [{}])[0].get("name") == "shulker_backpack:large_shulker_backpack"
          and small_loot.get("pools", [{}])[0].get("functions", [{}])[0].get("function")
          == "sophisticatedbackpacks:copy_backpack_data"
          and large_loot.get("pools", [{}])[0].get("functions", [{}])[0].get("function")
          == "sophisticatedbackpacks:copy_backpack_data")
    check("31 两张配方解锁进度",
          small_adv.get("rewards", {}).get("recipes") == ["shulker_backpack:shulker_backpack"]
          and large_adv.get("rewards", {}).get("recipes") == ["shulker_backpack:large_shulker_backpack"])
    check("32 Curios 背部标签 / Carry On 黑名单包含两个物品",
          "shulker_backpack:shulker_backpack" in curios.get("values", [])
          and "shulker_backpack:large_shulker_backpack" in curios.get("values", [])
          and "shulker_backpack:shulker_backpack" in carryon.get("values", [])
          and "shulker_backpack:large_shulker_backpack" in carryon.get("values", []))
    check("33 无 TODO / 本机路径残留",
          "TODO" not in all_java
          and "C:\\Users" not in all_java
          and "AAAWorkersSpace" not in all_java)

    # --- docs / hygiene ------------------------------------------------------
    docs = ["README.md", "docs/当前状态.md", "docs/需求文档.md", "docs/测试规范.md", "docs/交接文档.md"]
    missing = [p for p in docs if not (ROOT / p).exists()]
    check("34 工程文档齐全", not missing, ", ".join(missing))
    check("35 .gitignore 忽略构建与缓存目录",
          all(token in text(".gitignore") for token in (".gradle-home/", "build/", "run/")))

    # --- jar -----------------------------------------------------------------
    jar_path = ROOT / f"build/libs/shulker_backpack-{mod_version}.jar"
    if jar_path.exists():
        with zipfile.ZipFile(jar_path) as zf:
            names = set(zf.namelist())
            jar_toml = zf.read("META-INF/mods.toml").decode("utf-8")
            manifest = zf.read("META-INF/MANIFEST.MF").decode("utf-8")
            tile_bytes = zf.read("org/ibeet/shulkerbackpack/mixin/BackpackTileTypeMixin.class")
        expected = {
            "org/ibeet/shulkerbackpack/ShulkerBackpackAddon.class",
            "org/ibeet/shulkerbackpack/ModContent.class",
            "org/ibeet/shulkerbackpack/ShulkerBackpackMetadata.class",
            "org/ibeet/shulkerbackpack/ShulkerBackpackBlock.class",
            "org/ibeet/shulkerbackpack/ShulkerBackpackColors.class",
            "org/ibeet/shulkerbackpack/client/ClientSetup.class",
            "org/ibeet/shulkerbackpack/client/CuriosClientCompat.class",
            "org/ibeet/shulkerbackpack/client/ThreeLayerBackpackModel.class",
            "org/ibeet/shulkerbackpack/client/ShulkerBackpackModel.class",
            "org/ibeet/shulkerbackpack/client/LargeShulkerBackpackModel.class",
            "org/ibeet/shulkerbackpack/compat/CuriosItemCompat.class",
            "org/ibeet/shulkerbackpack/compat/CuriosItemCompat$1.class",
            "org/ibeet/shulkerbackpack/mixin/BackpackTileTypeMixin.class",
            "org/ibeet/shulkerbackpack/mixin/BackpackModelManagerMixin.class",
            "org/ibeet/shulkerbackpack/mixin/BackpackWrapperColorMixin.class",
            "shulker_backpack.mixins.json",
            "META-INF/mods.toml",
            "pack.mcmeta",
            "assets/shulker_backpack/textures/block/shulker_backpack_main.png",
            "assets/shulker_backpack/textures/block/shulker_backpack_accent.png",
            "assets/shulker_backpack/textures/block/shulker_backpack_no_tint.png",
            "assets/shulker_backpack/models/block/shulker_backpack.json",
            "assets/shulker_backpack/models/block/large_shulker_backpack.json",
            "assets/shulker_backpack/textures/block/large_shulker_backpack_main.png",
            "assets/shulker_backpack/textures/block/large_shulker_backpack_accent.png",
            "assets/shulker_backpack/textures/block/large_shulker_backpack_no_tint.png",
            "data/shulker_backpack/recipes/shulker_backpack.json",
            "data/shulker_backpack/recipes/large_shulker_backpack.json",
            "data/shulker_backpack/loot_tables/blocks/shulker_backpack.json",
            "data/shulker_backpack/loot_tables/blocks/large_shulker_backpack.json",
            "data/curios/tags/items/back.json",
        }
        check("36 jar 内容齐全", expected <= names, ", ".join(sorted(expected - names)))
        check("37 jar 无内部目录 / 源码 / 未打包 Curios",
              not any(n.startswith(("tools/", "docs/", "backup/", "testconfig/")) or n.endswith(".java")
                      for n in names)
              and not any(n.startswith("top/theillusivec4/") for n in names))
        check("38 jar metadata 已展开且版本正确",
              "${" not in jar_toml
              and 'modId="shulker_backpack"' in jar_toml
              and f'version="{mod_version}"' in jar_toml
              and 'displayName="Sophisticated Backpacks: Shulker Backpack Addon"' in jar_toml)
        check("39 jar MANIFEST 带 MixinConfigs",
              "MixinConfigs: shulker_backpack.mixins.json" in manifest)
        check("40 jar 内方块实体 mixin 含 SRG 目标 m_155273_ / lambda",
              b"m_155273_" in tile_bytes and b"lambda$static$1" in tile_bytes
              and b"LARGE_SHULKER_BACKPACK_BLOCK" in tile_bytes)
        check("41 jar 内不含已删除的 12 列 / 行数 mixin 类",
              not any(n.endswith("BackpackWrapperMixin.class") or n.endswith("StorageScreenBaseMixin.class")
                      for n in names))
        check("42 jar 大小合理（> 12 KB）", jar_path.stat().st_size > 12_000, str(jar_path.stat().st_size))
    else:
        check("36-42 jar 检查（未构建，跳过）", True, str(jar_path))

    print()
    print(f"结果：{PASSES} PASS / {len(FAILS)} FAIL（共 {PASSES + len(FAILS)} 项）")
    for fail in FAILS:
        print("  - " + fail)
    return 1 if FAILS else 0


if __name__ == "__main__":
    sys.exit(main())
