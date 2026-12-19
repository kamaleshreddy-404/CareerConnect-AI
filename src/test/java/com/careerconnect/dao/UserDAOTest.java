package com.careerconnect.dao;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.careerconnect.model.Education;
import com.careerconnect.model.Experience;
import com.careerconnect.model.User;
import com.careerconnect.service.AuthService;
import com.careerconnect.util.DemoAccountInitializer;

class UserDAOTest {
    private static final String TEST_CAND_PWD = "Cand$Auth!8492";
    private static final String TEST_REC_PWD = "Recr#Auth!6371";
    private static final String TEST_ADM_PWD = "Admn%Auth!4918";

    private final UserDAO userDAO = new UserDAO();

    @BeforeAll
    static void configureIsolatedDemoProperties() {
        System.setProperty(DemoAccountInitializer.PROP_CANDIDATE, TEST_CAND_PWD);
        System.setProperty(DemoAccountInitializer.PROP_RECRUITER, TEST_REC_PWD);
        System.setProperty(DemoAccountInitializer.PROP_ADMIN, TEST_ADM_PWD);
        UserDAO.refreshConfiguredDemoPasswords();
    }

    @Test
    void authenticatesSeededUserCaseInsensitively() {
        User user = userDAO.authenticateUser("ALEX.STUDENT@COLLEGE.EDU", TEST_CAND_PWD);

        assertNotNull(user);
        assertEquals("Alex Johnson", user.getName());
        assertEquals("JOB_SEEKER", user.getRole());
    }

    @Test
    void rejectsCommonWeakSeedPassword() {
        assertNull(userDAO.authenticateUser("alex.student@college.edu", "password123"));
        assertNull(userDAO.authenticateUser("recruiter@techcorp.com", "password123"));
        assertNull(userDAO.authenticateUser("admin@careerconnect.ai", "password123"));
    }

    @Test
    void allThreeDemoAccountsHaveDistinctBcryptHashes() {
        User cand = userDAO.getUserByEmail("alex.student@college.edu");
        User rec = userDAO.getUserByEmail("recruiter@techcorp.com");
        User adm = userDAO.getUserByEmail("admin@careerconnect.ai");

        assertNotNull(cand);
        assertNotNull(rec);
        assertNotNull(adm);

        assertTrue(cand.getPassword().startsWith("$2a$"));
        assertTrue(rec.getPassword().startsWith("$2a$"));
        assertTrue(adm.getPassword().startsWith("$2a$"));

        Set<String> hashes = new HashSet<>(List.of(cand.getPassword(), rec.getPassword(), adm.getPassword()));
        assertEquals(3, hashes.size());
    }

    @Test
    void rejectsUnknownCredentials() {
        assertNull(userDAO.authenticateUser("unknown@example.com", "Wrong!Pass123"));
    }

    @Test
    void returnsSeededUserById() {
        User user = userDAO.getUserById(4);

        assertNotNull(user);
        assertEquals("alex.student@college.edu", user.getEmail());
    }

    @Test
    void returnsNullForUnknownUserId() {
        assertNull(userDAO.getUserById(Integer.MAX_VALUE));
    }

    @Test
    void returnsEducationForUser() {
        List<Education> education = userDAO.getUserEducation(4);

        assertEquals(1, education.size());
        assertEquals(4, education.get(0).getUserId());
        assertTrue(education.get(0).getDegree().contains("Computer Science"));
    }

    @Test
    void returnsExperienceForUser() {
        List<Experience> experience = userDAO.getUserExperience(4);

        assertEquals(1, experience.size());
        assertEquals(4, experience.get(0).getUserId());
        assertEquals("Software Engineer Intern", experience.get(0).getTitle());
    }

    @Test
    void resetsPasswordForKnownEmailAndRejectsWeakReset() {
        String email = "sarah.m@college.edu";

        assertFalse(userDAO.resetPassword(email, "password123"));
        assertTrue(userDAO.resetPassword(email, "Sarah#Strong!2026"));
        assertNotNull(userDAO.authenticateUser(email, "Sarah#Strong!2026"));
    }

    @Test
    void changePasswordVerifiesCurrentAndUpdatesHash() {
        AuthService authService = new AuthService();
        User target = new User();
        String tempEmail = "pwdchange_" + System.nanoTime() + "@college.edu";
        target.setName("Password Tester");
        target.setEmail(tempEmail);
        target.setPassword("Init!Pass#9012");
        assertTrue(authService.registerCandidate(target, "127.0.0.1"));

        String beforeHash = userDAO.getUserById(target.getId()).getPassword();
        assertEquals("invalid_current_password", authService.changePassword(target.getId(), "Wrong!Pass1", "Next!Pass#9012", "127.0.0.1"));
        assertEquals("weak_password", authService.changePassword(target.getId(), "Init!Pass#9012", "password123", "127.0.0.1"));
        assertEquals("password_reuse", authService.changePassword(target.getId(), "Init!Pass#9012", "Init!Pass#9012", "127.0.0.1"));

        assertEquals("ok", authService.changePassword(target.getId(), "Init!Pass#9012", "Next!Pass#9012", "127.0.0.1"));
        String afterHash = userDAO.getUserById(target.getId()).getPassword();
        assertFalse(beforeHash.equals(afterHash));
        assertNull(userDAO.authenticateUser(tempEmail, "Init!Pass#9012"));
        assertNotNull(userDAO.authenticateUser(tempEmail, "Next!Pass#9012"));
    }
}
