package com.example.saudejaconsultaservice.utils;

import java.time.LocalDateTime;

public class DataUtil {
    private DataUtil() {}

    public static String getDataFormatada(LocalDateTime data) {
        String dia = data.getDayOfMonth() + "";
        String mes = data.getMonthValue() + "";
        String ano = data.getYear() + "";
        String hora = data.getHour() + "";
        String minuto = data.getMinute() + "";
        return dia + "/" + mes + "/" + ano + " as " + hora + ":" + minuto;
    }
}
