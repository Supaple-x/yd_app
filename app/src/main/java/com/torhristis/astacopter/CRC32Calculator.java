package com.torhristis.astacopter;

public class CRC32Calculator {

    public byte[] crc32Calculator(byte[] data) {
        int crc = 0xFFFFFFFF;
        for (byte b : data) {
            crc = (crc >>> 8) ^ data[(crc ^ (b & 0xFF)) & 0xFF];
        }
        crc ^= 0xFFFFFFFF;
        // Возвращаем все 4 байта
        return new byte[] {
                (byte) (crc & 0xFF),
                (byte) ((crc >>> 8) & 0xFF),
                (byte) ((crc >>> 16) & 0xFF),
                (byte) ((crc >>> 24) & 0xFF)
        };
    }

    // Пример использования
//    public static void main(String[] args) {
//        String message = "Hello, World!";
//        byte[] data = message.getBytes();
//        byte[] checksum = crc32(data);
//
}