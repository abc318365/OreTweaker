# Contributing to this community port

This branch maintains compatibility with [Ore Tweaker 3.4.1](https://github.com/EwyBoy/OreTweaker/tree/186d3e1ad83ba53e58f65b826e4d7772b3abefed). Contributions retain the original [MIT license](LICENSE.md) and attribution. The original author is not responsible for support on this branch.

For a generation issue, start in a disposable world. Include the Minecraft, Forge and mod versions, the smallest JSON file that reproduces the behavior, both generator settings, the seed, dimension, chunk coordinates and whether those chunks were created before or after the change. Redact names, server addresses and authentication data. Use this fork's own discussion or issue channels if enabled. Avoid tagging upstream maintainers for port-specific problems.

For code changes, preserve existing rule files and avoid adding runtime dependencies without a clear need. Read [the implementation notes](docs/PORTING.md) and [validation guide](docs/VALIDATION.md). Run `./gradlew build` after a meaningful change and exercise the affected in-game path. Include both expected and observed behavior. Mark any unavailable checks explicitly.
