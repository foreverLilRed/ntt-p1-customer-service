package com.bank.customer.service;

import com.bank.customer.exception.BusinessException;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Validates allowed combinations of customer type and profile (RP2).
 */
@Component
public class CustomerProfileValidator {

    /**
     * Ensures VIP is only used with PERSONAL and PYME only with BUSINESS.
     *
     * @param type    customer type
     * @param profile customer profile (null treated as STANDARD)
     */
    public void validate(CustomerType type, CustomerProfile profile) {
        CustomerProfile resolved = profile == null ? CustomerProfile.STANDARD : profile;
        if (resolved == CustomerProfile.VIP && type != CustomerType.PERSONAL) {
            throw new BusinessException("VIP profile is only allowed for PERSONAL customers",
                    HttpStatus.BAD_REQUEST);
        }
        if (resolved == CustomerProfile.PYME && type != CustomerType.BUSINESS) {
            throw new BusinessException("PYME profile is only allowed for BUSINESS customers",
                    HttpStatus.BAD_REQUEST);
        }
    }
}
