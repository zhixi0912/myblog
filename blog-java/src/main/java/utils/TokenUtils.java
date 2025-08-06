package utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.apache.commons.lang3.time.DateUtils;

import java.util.Date;

public class TokenUtils {
  /**
   *  生成TOKEN
   * @param data
   * @param sign
   * @return
   */
  public static String createToken(String data, String sign) {
    return JWT.create().withAudience(data).withExpiresAt(DateUtils.addDays(new Date(), 1)).sign(Algorithm.HMAC256(sign));
  }
}
