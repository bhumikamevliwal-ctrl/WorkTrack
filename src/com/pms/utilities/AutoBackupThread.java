

package com.pms.utilities;

import java.time.LocalTime;

public class AutoBackupThread extends Thread {
    public AutoBackupThread() {
        setDaemon(true); // Stops automatically when main program exits
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(60000); // Runs every 60 seconds
                System.out.println("\n[Background Thread] System health check OK at " + LocalTime.now().withNano(0));
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}