package com.base.jwt;


import com.base.util.ZipUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Objects;

@Slf4j
@Data
public class UserBaseJwt implements Serializable {
    public static final String DELIM = "\\|";
    public static final String EMPTY_STRING = "<>";
    private Long tokenId;

    private Long accountId = -1L;
    private String kind = EMPTY_STRING; //token kind
    private String pemission = EMPTY_STRING;
    private Integer userKind = -1;
    private String username = EMPTY_STRING;
    private Boolean isSuperAdmin = false;

    public static UserBaseJwt decode(String input){
        UserBaseJwt result = null;
        try {
            String[] items = Objects.requireNonNull(ZipUtils.unzipString(input)).split(DELIM,7);
            if(items.length >= 6){
                result = new UserBaseJwt();
                result.setAccountId(parserLong(items[0]));
                result.setKind(checkString(items[1]));
                result.setPemission(checkString(items[2]));
                result.setUserKind(parserInt(items[3]));
                result.setUsername(checkString(items[4]));
                result.setIsSuperAdmin(checkBoolean(items[5]));
            }
        }catch (Exception e){
            log.error(e.getMessage(),e);
        }
        return  result;
    }

    private static Long parserLong(String input){
        try{
            Long out = Long.parseLong(input);
            if(out > 0){
                return  out;
            }
        }catch (Exception e){
            log.error(e.getMessage(),e);
        }
        return null;
    }

    private static Integer parserInt(String input){
        try{
            Integer out = Integer.parseInt(input);
            if(out > 0){
                return  out;
            }
        }catch (Exception e){
            log.error(e.getMessage(),e);
        }
        return null;
    }

    private static String checkString(String input){
        if(!input.equals(EMPTY_STRING)){
            return  input;
        }
        return  null;
    }

    private static Boolean checkBoolean(String input){
        try{
            return Boolean.parseBoolean(input);
        }catch (Exception e){
            log.error(e.getMessage(),e);
            return false;
        }
    }
}
