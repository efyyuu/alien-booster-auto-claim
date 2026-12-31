/** Separate app_process identity so bootstrap never selects the original helper. */
public final class OppoDualDaemon {
    public static void main(String[] args) throws Exception {
        DualDaemon.main(args);
    }
}
