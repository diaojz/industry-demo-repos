package com.zykj.his.service.impl;

import com.zykj.his.service.YibaoSettleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 医保住院结算测算实现。
 *
 * <p>规则（某省 2023 统筹方案，简化版）：
 * <ul>
 *   <li>起付线：职工 1300 元，居民 800 元；</li>
 *   <li>乙类目录先自付 10%，剩余进入统筹分段报销；</li>
 *   <li>统筹段报销比例：职工 85%，居民 70%；</li>
 *   <li>年度封顶线（统筹基金）：30 万元。</li>
 * </ul>
 */
@Slf4j
@Service
public class YibaoSettleServiceImpl implements YibaoSettleService {

    private static final double STAFF_DEDUCTIBLE = 1300.0;
    private static final double RESIDENT_DEDUCTIBLE = 800.0;
    private static final double STAFF_RATIO = 0.85;
    private static final double RESIDENT_RATIO = 0.70;
    private static final double CLASS_B_SELF_RATIO = 0.10;
    private static final double FUND_CAP = 300000.0;

    @Override
    public SettleResult settleInpatient(double totalFee, double classBFee, double selfFee, int ybType) {
        SettleResult r = new SettleResult();
        r.totalFee = totalFee;

        boolean isStaff = ybType == 1;
        double deductible = isStaff ? STAFF_DEDUCTIBLE : RESIDENT_DEDUCTIBLE;
        double ratio = isStaff ? STAFF_RATIO : RESIDENT_RATIO;

        // 乙类先自付部分
        double classBSelf = classBFee * CLASS_B_SELF_RATIO;

        // 进入统筹分段计算的费用 = 总费用 - 全自费 - 乙类先自付 - 起付线
        double payableBase = totalFee - selfFee - classBSelf - deductible;
        if (payableBase < 0) {
            payableBase = 0;
        }

        double fundPay = payableBase * ratio;
        // 封顶线截断
        if (fundPay > FUND_CAP) {
            fundPay = FUND_CAP;
        }

        r.fundPay = fundPay;
        r.selfPay = totalFee - fundPay;

        log.info("医保住院测算 total={}, fund={}, self={}", r.totalFee, r.fundPay, r.selfPay);
        return r;
    }
}
