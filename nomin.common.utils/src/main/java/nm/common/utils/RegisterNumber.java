package nm.common.utils;

import java.util.Calendar;

/**
 * check register number
 *
 * @author toog
 */
public class RegisterNumber {

    private static final String REG_1 = "чабвдгежзрийклмнопстуфцхщыьэяюш";
    private static final String REG_2 = "24010203050406070817091011121314151618192021232226272829313025";

    private static int RegisterNumber(String register) {
        Integer count = 0;
        for (int i = 0; i < REG_1.length(); i++) {
            if (REG_1.substring(i, i + 1).equals(register.substring(0, 1))) {
                count = i + 1;
            }
        }

        int wordCount = new Integer(REG_2.substring(count * 2 - 2, count * 2 - 1)) + (2 * new Integer(
                REG_2.substring(count * 2 - 1, count * 2)));
        for (int i = 0; i < REG_1.length(); i++) {
            if (REG_1.substring(i, i + 1).equals(register.substring(1, 2))) {
                count = i + 1;
            }
        }

        wordCount = wordCount + 3 * new Integer(REG_2.substring(count * 2 - 2, count * 2 - 1)) + 4
                * new Integer(REG_2.substring(count * 2 - 1, count * 2));
        return (wordCount % 11);
    }

    public static Boolean IsValidRegisterNumber(String registerNum) {

        try {
            if (registerNum.length() != 10) {
                return false;
            }

            registerNum = registerNum.toLowerCase();

            // if (registerNum.substring(0, 2).contains("юд")) {
            // return false;
            // }
            try {
                Integer isNumeric = new Integer(registerNum.substring(2, 10));
            } catch (NumberFormatException e) {
                return false;
            }
            int birthDay = new Integer(registerNum.substring(6, 8));
            if (birthDay > 32 || birthDay == 0) {
                return false;
            }

            try {
                if (GetBirthDate(registerNum) == null) {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }

            int sum = 0;
            int indexValue = 0;
            int secureCode = -1;
            for (int i = 2; i < registerNum.length(); i++) {
                indexValue = new Integer(registerNum.substring(i, i + 1));
                switch (i) {
                    case 2:
                        sum += 5 * indexValue;
                        break;
                    case 3:
                        sum += 6 * indexValue;
                        break;
                    case 4:
                        sum += 7 * indexValue;
                        break;
                    case 5:
                        sum += 8 * indexValue;
                        break;
                    case 6:
                        sum += 9 * indexValue;
                        break;
                    case 7:
                        sum += 8 * indexValue;
                        break;
                    case 8:
                        sum += 7 * indexValue;
                        break;
                    case 9:
                        secureCode = indexValue;
                        break;
                }
            }

            int errorCode = sum % 11;
            int registerNumber = RegisterNumber(registerNum);
            int result = errorCode + registerNumber;
            if (result == 10) {
                result = 1;
            } else if (result > 10) {
                result = result - 11;
            }
            return (result == secureCode);
        } catch (Exception e) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static int GetAge(String registerNum) {
        try {
            return (Calendar.getInstance().getTime()).getYear() - GetBirthDate(registerNum).getYear();
        } catch (Exception e) {
            return 0;
        }
    }

    public static String GetSexCode(String registerNum) {
        if (registerNum.isEmpty()) {
            return null;
        }
        if (registerNum.length() != 10) {
            return null;
        }
        switch (registerNum.substring(8, 9)) {
            case "1":
            case "3":
            case "5":
            case "7":
            case "9":
                return "Male";
            case "0":
            case "2":
            case "4":
            case "6":
            case "8":
                return "Female";
            default:
                return null;
        }
    }

    public static Boolean GetSex(String registerNum) {
        if ((registerNum.isEmpty())) {
            return null;
        }
        if (registerNum.length() != 10) {
            return null;
        }
        switch (registerNum.substring(8, 9)) {
            case "1":
            case "3":
            case "5":
            case "7":
            case "9":
                return true;
            case "0":
            case "2":
            case "4":
            case "6":
            case "8":
                return false;
            default:
                return null;
        }
    }

    public static java.util.Date GetBirthDate(String registerNum) {
        try {
            if (registerNum.isEmpty()) {
                return null;
            }
            if (registerNum.length() != 10) {
                return null;
            }

            int year = 0;
            int month = new Integer(registerNum.substring(4, 6));

            if (!((month > 0 && month <= 12) || (month > 20 && month <= 32))) {
                return null;
            }

            if (month > 12) {
                month -= 20;
                year = new Integer("20" + registerNum.substring(2, 4));
            } else {
                year = new Integer("19" + registerNum.substring(2, 4));
            }

            int day = new Integer(registerNum.substring(6, 8));

            return new java.util.Date(year - 1900, month - 1, day);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Boolean checkRegister(String registerNumber) {
        Boolean result;
        try {
            String varRegisterNumber = registerNumber.toLowerCase().trim();

            String reg1 = "чабвдгежзрийклмнопстуфцхщыьэяюш";
            String reg2 = "24010203050406070817091011121314151618192021232226272829313025";
            String too = "1234567890";
            int k, s1 = 0, j, s = 0;
            String a = "5678987";

            int check_int = 0;
            if (varRegisterNumber.length() == 10) {
                try {
                    Integer integer = new Integer(varRegisterNumber.substring(2, 8));
                } catch (NumberFormatException e) {
                    return false;
                }
            }

            if (reg1.contains(varRegisterNumber.substring(0, 1)) && reg1.contains(varRegisterNumber.substring(1, 2))) {
                for (int kk = 2; kk < 9; kk++) {
                    if (too.contains(varRegisterNumber.substring(kk - 1, kk))) {
                        kk = 10;
                        String odor = varRegisterNumber.substring(6, 7) + varRegisterNumber.substring(7, 8);
                        int odor_int = Integer.parseInt(odor);
                        if (odor_int < 32 && odor_int > 0) {
                            check_int = 1;
                        } else {
                            return false;
                        }
                    }
                }
                if (check_int == 1) {
                    for (int ii = 0; ii < 7; ii++) {
                        s = s + Integer.parseInt(varRegisterNumber.substring(ii + 2, ii + 3))
                                * Integer.parseInt(a.substring(ii, ii + 1));
                    }
                    for (int ii = 0; ii < 2; ii++) {
                        j = reg1.indexOf(varRegisterNumber.substring(ii, ii + 1));
                        if (ii == 0) {
                            s1 = Integer.parseInt(reg2.substring(j * 2, j * 2 + 1))
                                    + 2 * Integer.parseInt(reg2.substring(j * 2 + 1, j * 2 + 2));
                        } else {
                            s1 = s1 + 3 * Integer.parseInt(reg2.substring(j * 2, j * 2 + 1))
                                    + 4 * Integer.parseInt(reg2.substring(j * 2 + 1, j * 2 + 2));
                        }
                    }
                    k = s1 % 11 + s % 11;
                    if (k == 10) {
                        k = 1;
                    }
                    if (k > 10) {
                        k = k - 11;
                    }
                    if (Integer.parseInt(varRegisterNumber.substring(9)) != k) {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
            result = true;
        } catch (NumberFormatException e) {
            return false;
        }
        return result;
    }
}
