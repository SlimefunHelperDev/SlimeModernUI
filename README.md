# Slime Modern UI

SlimefunHelper 的 ModernUI ClickGui 插件。界面按 ModernUI Addon 的方式将各模块分类显示为可拖动的独立窗口；左键切换模块，右键打开该模块的配置界面。

## 配置

在 SlimefunHelper 的模块配置中打开 `ModernUI`，可以选择 Latte、Frappé、Macchiato 或 Mocha，调整强调色、窗口圆角、透明度、分类窗口宽度和间距。配置由 SlimefunHelper 的 `Config` / `ModulePath` 接口管理，并保存到运行时的 `slime-modern-ui.yml`。

## 环境

- Minecraft 1.21.1–1.21.11
- Java 21+
- SlimefunHelper 1.2.2.1+

构建目标为 Minecraft 1.21.11，可使用 `gradlew build` 构建。
