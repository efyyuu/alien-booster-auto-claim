/** Host-side checks: no phone, shell access or input injection. */
public final class ColorOsRecoveryTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        String pkg = "com.oplus.securitypermission";
        String dialog = "com.oplusos.securitypermission.permission.ui.AppStartConfirmDialogActivity";
        for (int user : new int[]{0, 10, 11}) {
            PhoneBatch.Outside w = new PhoneBatch.Outside(pkg, dialog, user);
            check(PhoneBatch.isStartDialog(w, user));
            check(!PhoneBatch.isStartDialog(w, user + 1));
            check(!PhoneBatch.isStartDialog(new PhoneBatch.Outside(pkg, dialog + "Other", user), user));
            check(!PhoneBatch.isStartDialog(new PhoneBatch.Outside("other.pkg", dialog, user), user));
            check(!DualDaemon.isQuickGame(w));
        }
        String engine = "com.nearme.instant.platform";
        String launcher = "com.nearme.instant.quickgame.GameActivity$GameLauncher";
        for (int i = 0; i < 5; i++) {
            check(DualDaemon.isQuickGame(new PhoneBatch.Outside(engine, launcher + i, 0)) == (i == 2 || i == 3));
            check(!DualDaemon.isQuickGame(new PhoneBatch.Outside(engine, launcher + i, 10)));
        }
        check(!DualDaemon.isQuickGame(new PhoneBatch.Outside("com.heytap.browser",
            "com.android.browser.BrowserActivity", 0)));
        String op = "REQUEST_INSTALL_PACKAGES: ";
        check(DualDaemon.explicitDenial(op + "ignore; rejectTime=1"));
        check(DualDaemon.explicitDenial(op + "deny\n"));
        for (String unknown : new String[]{"", "No operations.\nDefault mode: default", op + "allow",
                op + "default", op + "denyOther", op + "ignore\n" + op + "allow", "Error: " + op + "deny"}) {
            check(!DualDaemon.explicitDenial(unknown));
        }
        System.out.println("ColorOS window identity and installation protection checks passed");
    }
}
