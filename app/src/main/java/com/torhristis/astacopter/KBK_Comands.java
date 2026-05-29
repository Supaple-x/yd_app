package com.torhristis.astacopter;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class KBK_Comands {

    private static int numberPasceg = 0;
    CRC16Calculator crc = new CRC16Calculator();
    private long epoch = 0; // время эпохи, например 1970-01-01
    private long now; // текущее время
    public void CMD_KBK_OFF(String ipAddress, int port, int comands) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[9];

            // Заголовки
            data[0] = (byte) 'R';
            data[1] = (byte) 'A';
            data[2] = (byte) 'D';

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[3] = timeBytesFull[4];
            data[4] = timeBytesFull[5];
            data[5] = timeBytesFull[6];
            data[6] = timeBytesFull[7];

            data[7] =(byte) comands;

            data[8] = (byte) 0;


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Отправка UDP пакета
            InetAddress address = InetAddress.getByName(ipAddress);
            DatagramPacket packet = new DatagramPacket(crcData, crcData.length, address, port);
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.send(packet);
             //   System.out.println(" Пакет - " + bytesToHex(crcData) );
             //   System.out.println(" Пакет ушел в - " + port + " " + ipAddress );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public  String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF); // Преобразуем байт в hex
            if (hex.length() == 1) {
                hexString.append('0'); // Добавляем ведущий ноль, если необходимо
            }
            hexString.append(hex);
        }
        return hexString.toString().toUpperCase(); // Приводим к верхнему регистру
    }
}
