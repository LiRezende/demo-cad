package returnapp.dev.demo_cad.controller;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import returnapp.dev.demo_cad.dto.UserDto;
import returnapp.dev.demo_cad.entity.UserEntity;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private DynamoDbTemplate dynamoDbTemplate;
    private final DynamoDbEnhancedClient enhancedClient;

    public UserController(DynamoDbTemplate dynamoDbTemplate, DynamoDbEnhancedClient enhancedClient) {
        this.dynamoDbTemplate = dynamoDbTemplate;
        this.enhancedClient = enhancedClient;
    }

    @PostMapping("/user")
    public ResponseEntity<Void> createUser(@RequestBody UserDto userDto) {
        var user = UserEntity.userEntity(userDto);
        dynamoDbTemplate.save(user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserEntity> getUser(@PathVariable("userId") String userId) {

        var user = dynamoDbTemplate.load(Key.builder().partitionValue(userId).build(), UserEntity.class);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<UserEntity>> getUser() {

        DynamoDbTable<UserEntity> userTable = enhancedClient.table("user_entity", TableSchema.fromBean(UserEntity.class));

        Iterable<UserEntity> users = userTable.scan().items();

        return ResponseEntity.ok(StreamSupport.stream(users.spliterator(), false).toList());
    }

    @PutMapping("/user/{userId}")
    public ResponseEntity<Void> updateUser(@PathVariable("userId") String userId, @RequestBody UserDto dto) {

        var user = dynamoDbTemplate.load(Key.builder().partitionValue(userId).build(), UserEntity.class);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        user.setEmail(dto.email());
        dynamoDbTemplate.save(user);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{id}/{email}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id,
            @PathVariable String email) {

        var table = enhancedClient.table("user_entity", TableSchema.fromBean(UserEntity.class));

        var key = Key.builder()
                .partitionValue(id)
                .sortValue(email)
                .build();

        var existing = table.getItem(key);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        table.deleteItem(key);

        return ResponseEntity.noContent().build();
    }
}
