package com.zykj.his.service;

/**
 * 医保结算服务（YB Settlement）。
 * 负责门诊/住院费用的统筹支付测算：起付线（deductible）、报销比例、封顶线（cap），
 * 区分医保目录甲乙类（甲类全报、乙类先自付一定比例）。
 */
public interface YibaoSettleService {

    /** 结算测算结果 */
    class SettleResult {
        /** 总费用 */
        public double totalFee;
        /** 个人自付（自费 + 乙类先自付 + 起付线 + 超封顶部分） */
        public double selfPay;
        /** 统筹基金支付 */
        public double fundPay;
    }

    /**
     * 住院费用医保测算。
     *
     * @param totalFee     本次住院总费用
     * @param classBFee    其中乙类目录费用（需先自付 10%）
     * @param selfFee      其中全自费费用（医保目录外）
     * @param ybType       医保类型 1=职工 2=居民
     * @return 测算结果
     */
    SettleResult settleInpatient(double totalFee, double classBFee, double selfFee, int ybType);
}
