# Sodium Fullscreen Fix

面向 Minecraft 1.21.11 Fabric 客户端的小型兼容补丁。

进入新服务器后，模组会等待 3 秒，然后将 Cubes Without Borders 的无边框模式短暂切换为关闭，再恢复为无边框。这个过程用于规避 Sodium 与光影组合下偶发的方块不渲染问题。相同地址内的子服务器切换不会重复触发。

## 环境要求

- Minecraft 1.21.11
- Java 21 或更高版本
- Fabric Loader 0.19.3 或更高版本
- Fabric API
- Cubes Without Borders 3.0.0-build.14 或更高版本
- Sodium 0.8.x（建议安装）

## 构建

```powershell
.\gradlew.bat build
```

构建产物位于 `build/libs/sodium-fullscreen-fix-4.1.1+1.21.11.jar`。

## 工作方式

1. 监听 Fabric 客户端的服务器连接事件。
2. 忽略相同服务器地址内的子服切换。
3. 仅在当前模式为 `BORDERLESS` 时执行重置。
4. 先切换到 `OFF`，1.2 秒后恢复 `BORDERLESS`。

## 许可证

MIT
