package returnapp.dev.demo_cad.service;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import returnapp.dev.demo_cad.dto.UserRecordDto;
import returnapp.dev.demo_cad.entity.UserEntity;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class UserServiceImpl implements UserService {

    private final DynamoDbTemplate dynamoDbTemplate;
    private final DynamoDbEnhancedClient enhancedClient;

    public UserServiceImpl(DynamoDbTemplate dynamoDbTemplate, DynamoDbEnhancedClient enhancedClient) {
        this.dynamoDbTemplate = dynamoDbTemplate;
        this.enhancedClient = enhancedClient;
    }


    @Override
    public UserEntity createUser(UserRecordDto dto) {
        var user = UserEntity.userEntity(dto);
        return dynamoDbTemplate.save(user);
    }

    @Override
    public UserEntity getUser(String id, String email) {
        var table = enhancedClient.table("user_entity", TableSchema.fromBean(UserEntity.class));
        UserEntity user = table.getItem(
                Key.builder()
                        .partitionValue(id)
                        .sortValue(email)
                        .build()
        );

        if (user == null) {
            throw new RuntimeException("User not found: email = " + email);
        }

        return user;
    }

    @Override
    public List<UserEntity> listAllUsers() {
        DynamoDbTable<UserEntity> userTable = enhancedClient.table("user_entity", TableSchema.fromBean(UserEntity.class));
        Iterable<UserEntity> users = userTable.scan().items();
        return StreamSupport.stream(users.spliterator(), false).toList();
    }

    @Override
    public UserEntity updateUser(String id, String email, UserRecordDto dto) {
        var table = enhancedClient.table("user_entity", TableSchema.fromBean(UserEntity.class));

        UserEntity user = table.getItem(
                Key.builder()
                        .partitionValue(id)
                        .sortValue(email)
                        .build()
        );

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        user.setEmail(dto.email());
        table.updateItem(user);
        return user;
    }

    @Override
    public ResponseEntity<Object> deleteUser(String id, String email) {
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
