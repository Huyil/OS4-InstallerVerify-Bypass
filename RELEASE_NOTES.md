## 功能

关闭 HyperOS 4（OS4）安装器的「频繁安装应用 → 风险验证」拦截。

同一个安装器应用 24 小时内安装次数达到阈值时，系统会弹出
「今日安装应用次数过于频繁，请先进行风险验证」。本模块 hook
`RiskControlRules#getCurrentLevel()`，让该判定恒为 0。

## 安装

1. 安装下方 APK
2. LSPosed 管理器 → 模块 → 启用「OS4 安装校验绕过」
3. 作用域勾选「应用包管理组件」(`com.miui.packageinstaller`)

## 验证环境

| 项目 | 版本 |
| --- | --- |
| 系统 | HyperOS 4.0.6.0.XBLCNXM（V816），Android 17 |
| 安装器 | com.miui.packageinstaller 5.5.5.0.0-20260821 |
| 框架 | LSPosed 2.2.1 |

## 回退

LSPosed 里停用或卸载即可，不改动系统文件。

## 风险提示

关闭的是系统自带安装风控，仅限自有设备、自担风险使用。
