package returnapp.dev.demo_cad.service;

import org.springframework.http.ResponseEntity;
import returnapp.dev.demo_cad.dto.UserRecordDto;
import returnapp.dev.demo_cad.entity.UserEntity;

import java.util.List;

public interface UserService {
    UserEntity createUser(UserRecordDto dto);

    UserEntity getUser(String id, String email);

    List<UserEntity> listAllUsers();

    UserEntity updateUser(String id, String email, UserRecordDto dto);

    ResponseEntity<Object> deleteUser(String id, String email);
}
