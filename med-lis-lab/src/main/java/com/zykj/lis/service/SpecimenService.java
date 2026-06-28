package com.zykj.lis.service;

import com.zykj.lis.domain.Specimen;

import java.util.List;

public interface SpecimenService {

    /** 登记标本（贴管/采集） */
    Long register(Specimen specimen);

    /** 签收（进入检验科，开始计 TAT） */
    void receive(String barcode);

    /** 拒收（溶血/凝块/量不足等不合格标本） */
    void reject(String barcode, String reason);

    Specimen getByBarcode(String barcode);

    List<Specimen> search(String keyword);
}
