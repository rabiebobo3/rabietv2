package com.rabie.tv2.domain.account

import org.junit.Assert.*
import org.junit.Test

class AccountAdmission191Test {
    private val policy = AccountAdmission191
    @Test fun missingPasswordPrecedesAllOtherFailures() { assertEquals(AccountAdmission191.Rejection.MISSING_PASSWORD, policy.login("", "x", "true", "2000-01-01")) }
    @Test fun wrongPasswordPrecedesBlock() { assertEquals(AccountAdmission191.Rejection.WRONG_PASSWORD, policy.login("a", "b", "true", "")) }
    @Test fun blockPrecedesExpired() { assertEquals(AccountAdmission191.Rejection.BLOCKED, policy.login("a", "a", "TRUE", "2000-01-01")) }
    @Test fun activeLoginIsAdmitted() { assertNull(policy.login("a", "a", "false", "")) }
    @Test fun expiredLoginIsRejected() { assertEquals(AccountAdmission191.Rejection.EXPIRED, policy.login("a", "a", "", "2000-01-01")) }
    @Test fun sessionPasswordChangeRequiresTwoNonemptyPasswords() { assertNull(policy.session("", "saved", "", "")); assertNull(policy.session("remote", "", "", "")); assertEquals(AccountAdmission191.Rejection.PASSWORD_CHANGED, policy.session("a", "b", "", "")) }
    @Test fun sessionBlockAndExpiryPrecedePasswordChange() { assertEquals(AccountAdmission191.Rejection.BLOCKED, policy.session("a", "b", "1", "2000-01-01")); assertEquals(AccountAdmission191.Rejection.EXPIRED, policy.session("a", "b", "0", "2000-01-01")) }
}
