// Evaluates the installed `baseui` npm package and dumps its tokens as JSON.
// Usage (from the repo root): node kmp/tools/extract-baseui.cjs > kmp/tools/baseui.json
const path = require("path");
const req = require("module").createRequire(path.join(process.cwd(), "package.json"));
const { LightTheme, DarkTheme } = req("baseui");
const { primitiveLightColors, primitiveDarkColors } = req("baseui/tokens");
process.stdout.write(JSON.stringify({ version: req("baseui/package.json").version, light: LightTheme, dark: DarkTheme, primitiveLightColors, primitiveDarkColors }, null, 1));
