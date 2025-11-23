package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserDAO {

    User register(User user) throws SQLException;

    User login(String username, String password) throws SQLException;

    List<User> getAll() throws SQLException;
}
