# OS4-InstallerVerify-Bypass — 关闭 HyperOS 4 安装器的「频繁安装 → 风险验证」

`com.miui.packageinstaller`（应用包管理组件）在同一个安装器应用 24 小时内安装次数达到阈值时，
会弹出「风险验证」弹窗拦截安装：

> Edge 今日安装应用次数过于频繁，为了确认是您本人操作，请先进行风险验证

本模块用 LSPosed hook 掉该判定，让安装流程的「风险验证」不再触发。

## 原理

反编译 `MIUIPackageInstaller.apk`（HyperOS 4.0.6.0 / 安装器 5.5.5.0.0）后的调用链：

```
InstallPrepareAlertActivity.e1()
  └─ l2/Q.e(installerPkg)               // 取持久化的 RiskControlRules
       └─ RiskControlRules.getCurrentLevel()
            └─ l2/A.g(pkg, 24h)          // 统计 24h 内该安装器的安装次数
               ├─ 命中 riskControlAccountFirstVerifyCount → 返回 3
               ├─ 命中 riskControlSecurityVerifyCount     → 返回 2
               ├─ 命中 riskControlHumanVerifyCount        → 返回 1
               └─ 否则                                    → 返回 0
```

`e1()` 只在 `getCurrentLevel() > 0` 时向对话框队列加入 `u2/e`（风险验证）等条目。
所以把 `getCurrentLevel()` 恒置 0，三个阈值同时失效，弹窗不再出现。

## 安装

1. 安装 `dist/OS4-InstallerVerify-Bypass.apk`
2. 打开 LSPosed 管理器 → 模块 → 启用「OS4 安装校验绕过」
3. 作用域勾选 **应用包管理组件**（`com.miui.packageinstaller`）
4. 无需重启；重新从浏览器/文件管理器点 APK 安装即可

## 环境与兼容性

| 项目 | 版本 |
| --- | --- |
| 系统 | HyperOS 4.0.6.0.XBLCNXM（V816），Android 17 |
| 安装器 | com.miui.packageinstaller 5.5.5.0.0-20260821 |
| 框架 | LSPosed 2.2.1 |

其他版本系统上类名/方法名可能变化，本模块只 hook 一个方法，若失效可按「原理」重新定位并改 `HookEntry.java`。

## 构建

需要 `JDK`、`d8`（r8.jar）、`aapt`、`apksigner`：

```bash
./build.sh
```

产物为 `OS4-InstallerVerify-Bypass.apk`，签名使用本地 debug keystore（自用，未上架）。

## 回退

LSPosed 中停用或卸载本模块即可，不改动任何系统文件。

## 风险提示

关闭的是系统自带的一层安装风控，等于降低对「被诱导批量安装」的保护。
请仅在自有设备、自担风险的前提下使用，不要用于绕过他人设备的安全策略。

## License

MIT
