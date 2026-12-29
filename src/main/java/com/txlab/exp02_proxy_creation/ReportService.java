package com.txlab.exp02_proxy_creation;

import org.springframework.stereotype.Service;

/** Experiment 02: a bean advised by our own TracingAspect (no transactions involved). */
@Service
public class ReportService {

    @Traced
    public String monthly() {
        return "monthly report";
    }

    @Traced
    public String daily() {
        return "daily report";
    }

    @Traced
    public String monthlyAndDailyViaThis() {
        return monthly() + " + " + daily();
    }
}
