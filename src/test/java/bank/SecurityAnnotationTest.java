package bank;

import bank.annotations.Audited;
import bank.annotations.RequiresRole;
import bank.application.BankService;
import bank.application.TransferService;
import bank.domain.AccountNumber;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityAnnotationTest {

    @Test
    void servicesAreMarkedAsAudited() {
        assertTrue(TransferService.class.isAnnotationPresent(Audited.class));
        assertTrue(BankService.class.isAnnotationPresent(Audited.class));
    }

    @Test
    void closeAccountRequiresAdminRole() throws NoSuchMethodException {
        Method method = BankService.class.getMethod("closeAccount", AccountNumber.class);

        RequiresRole role = method.getAnnotation(RequiresRole.class);

        assertNotNull(role);
        assertEquals("ADMIN", role.value());
    }
}
