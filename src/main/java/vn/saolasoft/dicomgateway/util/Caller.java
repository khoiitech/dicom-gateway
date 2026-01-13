package vn.saolasoft.dicomgateway.util;

import vn.saolasoft.core.application.dto.EntityDto;

public class Caller extends EntityDto<Long> {

    public static Caller system() {
        Caller caller = new Caller();
        caller.setId(0L);
        return caller;
    }

}
