package com.example.sirh.modules.auth.client;

import com.example.sirh.modules.payroll.dto.UserDto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class UserServiceClient {

    private static final Map<String, UserDto> MOCK = new HashMap<>();

    static {
        MOCK.put("EMP001", new UserDto(
                "EMP001",
                LocalDate.of(2020, 1, 10),
                2,
                "Ahmed",
                "Kadar",
                "M",
                LocalDate.of(1990, 5, 15),
                "أحمد",
                "قدار",
                "AA123456",
                "PPR001",
                "Rue A",
                "10000",
                "Rabat",
                "MA"
        ));
        MOCK.put("EMP002", new UserDto(
                "EMP002",
                LocalDate.of(2019, 4, 20),
                1,
                "Sara",
                "Benzakour",
                "F",
                LocalDate.of(1992, 3, 22),
                "سارة",
                "بن ذكور",
                "BB987654",
                "PPR002",
                "Avenue B",
                "20000",
                "Casablanca",
                "MA"
        ));
    }

    public UserDto getUser(String matricule) {
        return MOCK.get(matricule);
    }

    public Map<String, UserDto> getUsersBulk(Set<String> matricules) {
        Map<String, UserDto> out = new HashMap<>();
        for (String m : matricules) {
            if (MOCK.containsKey(m)) out.put(m, MOCK.get(m));
        }
        return out;
    }
}
