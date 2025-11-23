package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.User;

public interface UserDAO {
    /**
     * Registrera och returnera User med satt id vid lyckat insert.
     * Returnera null vid fel.
     */
    User register(User user);

    /**
     * Logga in: returnera User (inkl. meddelanden för VG) eller null vid misslyckande.
     */
    User login(String username, String password);

    User findById(int id);
}
