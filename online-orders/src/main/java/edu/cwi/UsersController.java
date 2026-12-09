package edu.cwi;

import edu.cwi.data.MyBatisConfiguration;
import edu.cwi.data.User;
import edu.cwi.data.UserMapper;
import io.javalin.http.Context;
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
}
