package com.codingshuttle.linkedInProject.userService.utils;

import static org.mindrot.jbcrypt.BCrypt.*;

public class BCrypt {

    public static String hash(String s){
        return hashpw(s,gensalt());
    }

    public static boolean match(String textPassword,String hashedPassword){
        return checkpw(textPassword, hashedPassword);
    }
}
