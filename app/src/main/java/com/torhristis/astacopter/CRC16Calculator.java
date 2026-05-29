package com.torhristis.astacopter;

import java.util.Arrays;

public class CRC16Calculator {

    public byte[] CalculateSimpleChecksum(byte[] data) {
        // Вычисляем контрольную сумму
        byte CRC_A = 0;
        byte CRC_B = 0;
        // Копируем исходные данные
        byte[] result = Arrays.copyOf(data, data.length + 2);
        for (int i = 3; i < data.length; i++) {
            CRC_A += data[i];
            CRC_B += CRC_A;

            // Добавляем контрольную сумму (младший байт, затем старший)
            result[result.length - 2] = CRC_A;        // младший байт
            result[result.length - 1] = CRC_B;   // старший байт

        }
        return result;
    }


}