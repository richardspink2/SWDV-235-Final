package edu.cwi;

import edu.cwi.data.MyBatisConfiguration;
import edu.cwi.data.User;
import edu.cwi.data.UserMapper;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import org.apache.ibatis.session.SqlSession;
import org.mindrot.jbcrypt.BCrypt;

public class UsersController {

  public void create(Context ctx) {
    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {

      UserMapper userMapper = session.getMapper(UserMapper.class);
      User user = ctx.bodyAsClass(User.class);
      user.setRole("CUSTOMER");

      String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
      user.setPassword(hashedPassword);

      userMapper.insert(user);
      session.commit();
      ctx.cookieStore().set("user-id", user.getId());
      ctx.cookieStore().set("user-role", user.getRole());
      ctx.redirect("/orders");
    }
  }

  public void authenticateUser(Context ctx) {
    String username = ctx.formParam("username");
    String password = ctx.formParam("password");

    if (username == null || password == null) {
      ctx.cookieStore().clear();
      throw new UnauthorizedResponse();
    }

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {

      UserMapper userMapper = session.getMapper(UserMapper.class);
      User user = userMapper.getByUsername(username);

      if (user != null && BCrypt.checkpw(password, user.getPassword())) {
        ctx.cookieStore().set("user-id", user.getId());
        ctx.cookieStore().set("user-role", user.getRole());
        ctx.redirect("/orders");
        return;
      }

      ctx.cookieStore().clear();
      throw new UnauthorizedResponse();
    }
  }
}
