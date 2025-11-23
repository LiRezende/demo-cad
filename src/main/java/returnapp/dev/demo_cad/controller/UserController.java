package returnapp.dev.demo_cad.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import returnapp.dev.demo_cad.dto.UserRecordDto;
import returnapp.dev.demo_cad.entity.UserEntity;
import returnapp.dev.demo_cad.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/user")
    public ResponseEntity<Void> createUser(@RequestBody UserRecordDto userRecordDto) {

        if (userRecordDto == null) {
            return ResponseEntity.badRequest().build();
        }
        userService.createUser(userRecordDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}/{userEmail}")
    public ResponseEntity<UserEntity> getUser(@PathVariable("userId") String userId,
                                              @PathVariable("userEmail") String userEmail) {

        if (userId == null || userEmail == null) {
            ResponseEntity.badRequest().build();
        }
        var user = userService.getUser(userId,userEmail);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<UserEntity>> getAllUsers() {

        var users = userService.listAllUsers();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/user/{userId}/{userEmail}")
    public ResponseEntity<Void> updateUser(@PathVariable("userId") String userId,
                                           @PathVariable("userEmail") String userEmail,
                                           @RequestBody UserRecordDto userRecordDto) {

        if (userId == null || userRecordDto == null) {
            return ResponseEntity.badRequest().build();
        }
        userService.updateUser(userId, userEmail, userRecordDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{id}/{email}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id,
            @PathVariable String email) {

        userService.deleteUser(id, email);
        return ResponseEntity.noContent().build();
    }
}
