package com.torhristis.astacopter;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class FlySistemPtotocol {
    private static int numberPasceg = 0;
    CRC32Calculator crc32 = new CRC32Calculator();

    private long epoch = 0; // время эпохи, например 1970-01-01
    private long now; // текущее время

    //+ взлет
    public void CMD_NAV_TAKE_OFF(String ipAddress, int port, float latitude, float longitude, float altitude, float pathAngle, float groundSpeed, short satillates, byte gpsStatus  ) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[36];

            // Заголовки
            data[0] = (byte) 0xFF;
            data[1] = (byte) 0x05;

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 2);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[2] = sizeBytes[0];
            data[3] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[4] = packetNumberBytes[0];
            data[5] = packetNumberBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 8 байта времени
            data[6] = timeBytesFull[0];
            data[7] = timeBytesFull[1];
            data[8] = timeBytesFull[2];
            data[9] = timeBytesFull[3];
            data[10] = timeBytesFull[4];
            data[11] = timeBytesFull[5];
            data[12] = timeBytesFull[6];
            data[13] = timeBytesFull[7];

            // Добавляем float Latitude
            byte[] latitudeByte = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(latitude).array();
            System.arraycopy(latitudeByte, 0, data, 14, 4);

            // Добавляем float Longitude
            byte[] longitudeByte = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(longitude).array();
            System.arraycopy(longitudeByte, 0, data, 18, 4);

            // Добавляем float PathAngle Путевой угол (с приемника ГНСС)
            byte[] altitudeByte = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(altitude).array();
            System.arraycopy(altitudeByte, 0, data, 22, 4);

            // Добавляем float PathAngle Путевой угол (с приемника ГНСС)
            byte[] pathAngleByte = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(pathAngle).array();
            System.arraycopy(pathAngleByte, 0, data, 26, 4);


            // Добавляем float PathAngle Путевой угол (с приемника ГНСС)
            byte[] groundSpeedByte = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(groundSpeed).array();
            System.arraycopy(pathAngleByte, 0, data, 30, 4);

            // Satillates Количество спутников с приемника ГНСС
            byte[] satillatesByte = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(satillates).array();
            System.arraycopy(satillatesByte, 0, data, 34, 4);

            data[35] = (byte) gpsStatus;


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc32.crc32Calculator(data);
            // Увеличиваем счетчик пакетов


            // Отправка UDP пакета
            InetAddress address = InetAddress.getByName(ipAddress);
            DatagramPacket packet = new DatagramPacket(crcData, crcData.length, address, port);
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.send(packet);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}
