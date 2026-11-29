package com.dsh.noinstallverify;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * 关掉 MIUI/HyperOS 安装器的「频繁安装应用 → 风险验证」拦截。
 *
 * 判定链：InstallPrepareAlertActivity.e1()
 *   -> l2/Q.e(pkg) 取持久化的 RiskControlRules
 *   -> RiskControlRules.getCurrentLevel() 统计该安装器 24h 内安装次数
 *      命中阈值（human / security / accountFirst verify count）就返回 1/2/3，
 *      安装器据此弹出「风险验证」对话框。
 *
 * 这里把 getCurrentLevel() 恒置 0，等于上述三个阈值全部失效。
 */
public class HookEntry implements IXposedHookLoadPackage {

    private static final String TARGET = "com.miui.packageinstaller";
    private static final String TAG = "[DSH-InstallerVerify] ";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!TARGET.equals(lp.packageName)) return;

        XposedBridge.log(TAG + "inject " + lp.processName + " pid=" + android.os.Process.myPid());

        try {
            Class<?> rules = XposedHelpers.findClass(
                    "com.miui.packageInstaller.model.RiskControlRules", lp.classLoader);
            XposedHelpers.findAndHookMethod(rules, "getCurrentLevel", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object level = param.getResult();
                    param.setResult(Integer.valueOf(0));
                    if (level != null && !Integer.valueOf(0).equals(level)) {
                        XposedBridge.log(TAG + "suppress risk level " + level);
                    }
                }
            });
            XposedBridge.log(TAG + "hooked RiskControlRules#getCurrentLevel");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "hook failed: " + t);
            XposedBridge.log(t);
        }
    }
}
