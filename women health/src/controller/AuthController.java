package controller;

import dao.UserDao;
import model.User;

public class AuthController {
    private final UserDao userDao;

    public AuthController(UserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String username, String password) {
        return userDao.login(username, password);
    }

    public User register(String username, String password, String fullName) throws Exception {
        return userDao.create(username, password, fullName);
    }
}
