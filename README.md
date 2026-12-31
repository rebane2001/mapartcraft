# UGN MapArt

**Universal Gaming Network · Minecraft creator tools**

[Launch UGN MapArt](https://universal-gaming.github.io/UGN-mapart/) · [UGN Network](https://universalgaming.us/) · [Discord](https://discord.universalgaming.us/) · [Build status](https://github.com/Universal-Gaming/UGN-mapart/actions)

UGN MapArt is a cosmic-themed fork of [MapartCraft](https://github.com/rebane2001/mapartcraft), a browser-based Minecraft map art generator for survival builders and server administrators.

## Features

- Convert images into Minecraft map art with block palettes, dithering and staircasing.
- Preview maps, inspect material requirements and use custom blocks and presets.
- Export NBT structures, map data and supported split ZIP downloads.
- Use the original multilingual interface and FAQ.
...
## Native apps

[Windows portable EXE](https://github.com/Universal-Gaming/UGN-mapart/releases/latest/download/UGN-MapArt-Windows.exe) · [Android APK](https://github.com/Universal-Gaming/UGN-mapart/releases/latest/download/UGN-MapArt-Android.apk)

Both packages bundle the website and processing workers locally. Windows uses Electron; Android uses WebView and saves exports to Downloads. Android requires Android 10 or later. Initial APKs are debug-signed test builds; Windows packages are unsigned. Download links become available after the native build and publication workflow succeeds. Source is available in this repository under GPL-3.0.

## Development

The application uses React and runs as a static site. Use Node.js 22 and the OpenSSL legacy provider for the existing build toolchain.

```sh
npm install
NODE_OPTIONS=--openssl-legacy-provider npm start
NODE_OPTIONS=--openssl-legacy-provider npm run build
```

The environment assignment above is for POSIX shells. On PowerShell, set `$env:NODE_OPTIONS = '--openssl-legacy-provider'` before running the npm commands.

GitHub Actions builds the master branch and deploys the build directory to GitHub Pages. The public asset base is `/UGN-mapart`; hash routing supports navigation without server rewrite rules. Optional upstream tools use Python 3 and ImageMagick.

## License and upstream

UGN MapArt retains the original GPL-3.0 license and upstream attribution. The UGN changes focus on presentation and static hosting; the original MapartCraft project remains available at [rebane2001.com/mapartcraft](https://rebane2001.com/mapartcraft/).

# Credits/Thanks

- Minecraft for the block textures
- [KenPixel Mini Square](https://opengameart.org/content/kenney-fonts) font by [Kenney](https://www.kenney.nl/)
- [pako](https://www.npmjs.com/package/pako)'s zipping library
- [jszip](https://www.npmjs.com/package/jszip)'s zipping library
- [OpenMoji](https://github.com/hfg-gmuend/openmoji) for flags
- Translation credits can be seen on the translated pages
- [SelfAdjointOperator](https://github.com/SelfAdjointOperator) for some extra features
- Code contributors can be seen on the [contributions page](https://github.com/rebane2001/mapartcraft/graphs/contributors)
