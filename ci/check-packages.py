"""Assert that each shipped JAR owns exactly the features it advertises."""
import json
from pathlib import Path
from zipfile import ZipFile

version = Path("VERSION").read_text().strip()
base, = Path("build/dependencies").glob("abjection-*.jar")
addon = Path(f"build/libs/nsfwaddon-{version}.jar")
with ZipFile(base) as core, ZipFile(addon) as extra:
    info = json.loads(extra.read("fabric.mod.json"))
    parent = json.loads(core.read("fabric.mod.json"))
    assert parent["id"] == "abjection" and "nsfwaddon" not in parent["depends"]
    assert info["version"] == version and info["id"] == "nsfwaddon"
    assert info["name"] == "NSFW|Addon" and info["authors"] == ["Nekaiversy"]
    assert info["depends"]["abjection"] == ">=" + parent["version"]
    assert "${" not in json.dumps(info) and "jars" not in info
    for side in ["main", "client"]:
        for name in info["entrypoints"][side]:
            assert name.replace(".", "/") + ".class" in extra.namelist()
    for name in extra.namelist():
        assert not name.startswith(("io/github/safedecimal/", "assets/abjection/"))
        assert not name.endswith(".jar")
    forbidden = (b"suicide", b"selfharm", b"self_harm", b"selfdestruct", b"headgib",
                 b"head_bleed", b"headbleed", b"crisis_click", b"crisisbutton", b"crisisscreen",
                 b"crisisconfirmation", b"crisisclick", b"nsfwaddon")
    for name in core.namelist():
        data = name.encode().lower()
        if name.endswith((".class", ".json", ".txt")):
            data += core.read(name).lower()
        assert not any(word in data for word in forbidden), name
    lang = [json.loads(extra.read(f"assets/nsfwaddon/lang/{locale}.json")) for locale in ["en_us", "ru_ru"]]
    assert lang[0].keys() == lang[1].keys()
    for table in lang:
        assert all(k.startswith("nsfwaddon.") and value.strip() for k, value in table.items())
        for key in ["crisis.suicide", "crisis.sure", "crisis.confirm", "crisis.sending",
                    "self_harm.title", "self_harm.prompt", "thought.self_harm.urge",
                    "thought.self_harm.after", "suicide.unavailable", "self_harm.unavailable"]:
            assert "nsfwaddon." + key in table, key
    sounds = json.loads(extra.read("assets/nsfwaddon/sounds.json"))
    assert set(sounds) == {"crisis_click", "headgib", "selfdestruct1", "selfdestruct2"}
    for name, event in sounds.items():
        if "subtitle" in event:
            assert event["subtitle"] in lang[0]
        for sound in event["sounds"]:
            key = sound if isinstance(sound, str) else sound["name"]
            assert key == "nsfwaddon:" + name
            assert extra.read(f"assets/nsfwaddon/sounds/{name}.ogg")[:4] == b"OggS"
    from base64 import b64decode
    config = json.loads(extra.read("nsfwaddon.mixins.json"))
    assert info["mixins"] == ["nsfwaddon.mixins.json"]
    prefix = config["package"].replace(".", "/") + "/"
    for side in ("mixins", "client"):
        for mixin in config[side]:
            data = extra.read(prefix + mixin + ".class")
            assert b"org/spongepowered/asm/mixin/Mixin" in data
            if side == "mixins":
                assert b"net/minecraft/client/" not in data
    models = [k for k in extra.namelist() if k.endswith(".bbmodel")]
    assert len(models) == 10
    for k in models:
        model = json.loads(extra.read(k))
        assert model["outliner"] == [box["uuid"] for box in model["elements"]]
        assert model["elements"] and all(all(x < y for x, y in zip(c["from"], c["to"])) for c in model["elements"])
        assert b64decode(model["textures"][0]["source"].split(",")[1]) == extra.read(
            "assets/nsfwaddon/textures/organs/" + model["name"] + ".png")
    assert extra.read("assets/nsfwaddon/textures/effect/fragments.png").startswith(b"\x89PNG")
    print(f"PACKAGE_PASS addon={version} base={parent['version']} translations={len(lang[0])} sounds={len(sounds)}")
