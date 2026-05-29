package com.torhristis.astacopter;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SystemCommands {

    private static int numberPasceg = 0;
    CRC16Calculator crc = new CRC16Calculator();
    private long epoch = 0; // время эпохи, например 1970-01-01
    private long now; // текущее время

    //+ взлет
    public void CMD_NAV_TAKE_OFF(String ipAddress, int port, float doAltitude) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010A).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] altitudeBytes = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(doAltitude).array();

            System.arraycopy(altitudeBytes, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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


    //+ поправка угла азимута
    public void CMD_SET_OPTIC_FLOW_MAG_CORRECTOR(String ipAddress, int port, float deltaAngle) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0052).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] altitudeBytes = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(deltaAngle).array();

            System.arraycopy(altitudeBytes, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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



    //+посадка
    public void CMD_NAV_TO_LAND(String ipAddress, int port, float groundAlt, float speedDecAltitude, float altVel, float endVel) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[35];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010B).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] a = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(groundAlt).array();
            byte[] b = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(speedDecAltitude).array();
            byte[] c = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(altVel).array();
            byte[] y = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(endVel).array();

            System.arraycopy(a, 0, data, 19, 4);
            System.arraycopy(b, 0, data, 23, 4);
            System.arraycopy(c, 0, data, 27, 4);
            System.arraycopy(y, 0, data, 31, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

//+Развернуть аппарат на указанный в команде угол Yaw в системе геокоординат с заданной угловой скоростью. (=0 север, +90 восток, -90 запад и т.д.).

    public void CMD_NAV_SET_ABS_HEADING(String ipAddress, int port, float setHeading, float setHeadingRate) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[28];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010E).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHeading).array();
            byte[] setHeadingRate2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHeadingRate).array();

            System.arraycopy(setHeading1, 0, data, 19, 4);
            System.arraycopy(setHeadingRate2, 0, data, 23, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Угол, на который следует довернуть аппарат относительно текущего курса с заданной угловой скоростью.
    public void CMD_NAV_ADD_HEADING(String ipAddress, int port, float addHeading, float setHeadingRate) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[28];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010F).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] addHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(addHeading).array();
            byte[] setHeadingRate2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHeadingRate).array();

            System.arraycopy(addHeading1, 0, data, 19, 4);
            System.arraycopy(setHeadingRate2, 0, data, 23, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Лететь на точку с координатами GPS (Lat,Lon,alt) с заданными скоростями (hSpeed,vSpeed) без изменения ориентации аппарата по курсу Yaw. Высота указывается относительно точки взлета.
    public void CMD_NAV_SET_TARGET_ABS(String ipAddress, int port, double targetLat, double targetLon, float targetAlt, float hSpeedMax, float vSpeedMax) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[47];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0110).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] targetLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(targetLat).array();
            byte[] targetLon2 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(targetLon).array();
            byte[] targetAlt3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(targetAlt).array();
            byte[] hSpeedMax4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(hSpeedMax).array();
            byte[] vSpeedMax5 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(vSpeedMax).array();


            System.arraycopy(targetLat1, 0, data, 19, 8);
            System.arraycopy(targetLon2, 0, data, 27, 8);
            System.arraycopy(targetAlt3, 0, data, 35, 4);
            System.arraycopy(hSpeedMax4, 0, data, 39, 4);
            System.arraycopy(vSpeedMax5, 0, data, 43, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Установить вектор скорости движения аппарата относительно системы координат аппарата dVx, dVy, dVz на заданное время =t (в мс) от момента прихода команды (время ограничено TMAX=10сек).
    public void CMD_NAV_SET_MOVE(String ipAddress, int port, float dVx, float dVy, float dVz, int timeToMove) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[35];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0111).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] dVx1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVx).array();
            byte[] dVy2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVy).array();
            byte[] dVz3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVz).array();
            byte[] timeToMove4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(timeToMove).array();


            System.arraycopy(dVx1, 0, data, 19, 4);
            System.arraycopy(dVy2, 0, data, 23, 4);
            System.arraycopy(dVz3, 0, data, 27, 4);
            System.arraycopy(timeToMove4, 0, data, 31, 4);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Установить вектор скорости движения аппарата относительно системы геокоординат земли dVN, dVE, dVz на заданное время =t (в мс) от момента прихода команды (время ограничено TMAX=10сек).
    public void CMD_NAV_SET_MOVE_ABS(String ipAddress, int port, float dVN, float dVE, float dVz, float timeToMove) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[35];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0112).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] dVN1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVN).array();
            byte[] dVE2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVE).array();
            byte[] dVz3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(dVz).array();
            byte[] timeToMove4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(timeToMove).array();


            System.arraycopy(dVN1, 0, data, 19, 4);
            System.arraycopy(dVE2, 0, data, 23, 4);
            System.arraycopy(dVz3, 0, data, 27, 4);
            System.arraycopy(timeToMove4, 0, data, 31, 4);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-	Задать координаты точки "Дом".
    public void CMD_NAV_SET_HOME(String ipAddress, int port, double homeLat, double homeLon, float homeAlt) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[39];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0114).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] homeLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(homeLat).array();
            byte[] homeLon2 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(homeLon).array();
            byte[] homeAlt3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(homeAlt).array();


            System.arraycopy(homeLat1, 0, data, 19, 8);
            System.arraycopy(homeLon2, 0, data, 27, 8);
            System.arraycopy(homeAlt3, 0, data, 35, 4);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+	Лететь в точку "Дом".
    public void CMD_NAV_GOTO_HOME(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0115).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Ответ с данными о дате и времени автоматического запуска миссии. Точное время получаемо по GNSS. С учётом часового пояса. С точностью до 5мс
    public void CMD_NAV_MISS_EXEC_DTIME(String ipAddress, int port, byte enable, short year, byte month, byte day, byte hour, byte min, byte sec) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[28];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01A5).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] enable1 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(enable).array();
            byte[] year2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(year).array();
            byte[] month3 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(month).array();
            byte[] day4 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(day).array();
            byte[] hour5 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(hour).array();
            byte[] min6 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(min).array();
            byte[] sec7 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).putInt(sec).array();


            System.arraycopy(enable1, 0, data, 19, 1);
            System.arraycopy(year2, 0, data, 20, 2);
            System.arraycopy(month3, 0, data, 22, 1);
            System.arraycopy(day4, 0, data, 23, 1);
            System.arraycopy(hour5, 0, data, 24, 1);
            System.arraycopy(min6, 0, data, 25, 1);
            System.arraycopy(sec7, 0, data, 26, 1);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+	Стоп Двигателей (отключает двигатели). Срабатывает по 3 последовательным командам, между ними не должно быть других команд!
    public void CMD_NAV_MOTORS_OFF(String ipAddress,int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0109).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)







            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Запуск двигателей.
    public void CMD_NAV_MOTORS_ON(String ipAddress,int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0107).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)







            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-	Переслать точку полётного задание в САУ. Если выполнялось
// предыдущее полетное задание, то выполняется команда "Удержание", затем загружается новое задание, которое начнёт выполняться по команде "продолжить выполнение предыдущей команды" или "Начать выполнять задание".
    public void CMD_NAV_WRITE_POINT(String ipAddress,int port, short pointsCount, short	pointN, byte[] pointData) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[102];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0180).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            byte[] pointsCount1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) pointsCount).array();
            data[19] = pointsCount1[0];
            data[20] = pointsCount1[1];
            // Добавляем float doAltitude (4 байта)

            byte[] pointN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointN).array();
            data[21] = pointN1[0];
            data[22] = pointN1[1];

        //    byte[] pointData1 = ByteBuffer.allocate(1).order(ByteOrder.LITTLE_ENDIAN).put(pointData).array();

            System.arraycopy(pointData, 0, data, 23, 79);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

            // Отправка UDP пакета
            InetAddress address = InetAddress.getByName(ipAddress);
            DatagramPacket packet = new DatagramPacket(crcData, crcData.length, address, port);
            try (DatagramSocket socket = new DatagramSocket()) {

                socket.send(packet);
               Thread.sleep(10);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //+Получить полётное задание из аппарата.
    public void CMD_NAV_LOAD_POINT(String ipAddress, int port, short	pointStartN, short pointStopN) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0181).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] pointStartN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointStartN).array();
            byte[] pointStopN2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointStopN).array();



            System.arraycopy(pointStartN1, 0, data, 19, 2);
            System.arraycopy(pointStopN2, 0, data, 21, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+	Начать выполнять задание с указанной точки (загрузить параметры указанной точки, как целевой в текущем исполняемом задании)
    public void CMD_NAV_EXEC_POINT(String ipAddress, int port, short pointN) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[22];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0183).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] pointN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointN).array();




            System.arraycopy(pointN1, 0, data, 19, 2);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+	Дождаться выполнения текущей точки и остановиться (актуально только в полёте в режиме выполнения миссии).
    public void CMD_NAV_WAIT_POINT_AND_STOP(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0185).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+	Удалить полетное задание (очистить память САУ).
    public void CMD_NAV_CLEAR_WP(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0186).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Удалить из задания точки от N1 до N2 включительно.
    public void CMD_NAV_DELETE_WP(String ipAddress, int port, short	pointStartN	, short pointStopN) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0181).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] pointStartN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointStartN).array();
            byte[] pointStopN2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointStopN).array();



            System.arraycopy(pointStartN1, 0, data, 19, 2);
            System.arraycopy(pointStopN2, 0, data, 21, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Вставить точку задания в позицию N со сдвигом хвоста задания.
    public void CMD_NAV_INSERT_WP(String ipAddress, int port, short	pointN	, short pointData) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0188).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] pointN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointN).array();
            byte[] pointData2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(pointData).array();



            System.arraycopy(pointN1, 0, data, 19, 2);
            System.arraycopy(pointData2, 0, data, 21, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Запрос общего количества точек в загруженном сейчас в САУ полётном задании.
    public void CMD_NAV_GET_WP_COUNT(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0189).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Включить режим DISARM.
    public void CMD_DISARM(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x002F).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Сменить принцип управления дроном (ручной/автоматический/миссия и т.п.)
    public void CMD_SET_NAV_MODE(String ipAddress, int port, int mode) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001D).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(mode & 0x001D);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Использовать или нет модуль ГНСС.
    public void CMD_GNSS_USE(String ipAddress, int port, int state) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001C).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];


            data[19] = (byte)(state);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Это команда, подтверждающая удачное получения пакета.
//В параметрах возвращается заголовок пакета требующего подтверждения получения:
    public void CMD_ACK(String ipAddress, int port, short	packetNumber, short commandNumber, short commandType) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[26];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0000).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] packetNumber1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetNumber).array();
            byte[] commandNumber2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(commandNumber).array();
            byte[] commandType3 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(commandType).array();




            System.arraycopy(packetNumber1, 0, data, 19, 2);
            System.arraycopy(commandNumber2, 0, data, 21, 2);
            System.arraycopy(commandType3, 0, data, 23, 2);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Ответ на запрос идентификатора устройства
    public void CMD_DEVICE_INFO(String ipAddress, int port, short	devType, float devVers, float ProtocolVers, int devName) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[34];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0002).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] devType1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(devType).array();
            byte[] devVers2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(devVers).array();
            byte[] ProtocolVers3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(ProtocolVers).array();
            byte[] devName4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(devName).array();




            System.arraycopy(devType1, 0, data, 19, 2);
            System.arraycopy(devVers2, 0, data, 21, 4);
            System.arraycopy(ProtocolVers3, 0, data, 25, 4);
            System.arraycopy(devName4, 0, data, 29, 4);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //-Запрос идентификатора устройства
    public void CMD_GET_DEVICE_INFO(String ipAddress, int port) {
        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[19];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0001).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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


    //+Включить или выключить (зависит от параметров) передачу пресетов телеметрии.
    public void CMD_TELEM_ENABLE(String ipAddress, int port, int bitmask) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0116).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)

            byte[] bitmask1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(bitmask).array();



            System.arraycopy(bitmask1, 0, data, 19, 4);




            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Отключить передачу телеметрии.

    public void CMD_TELEM_DISABLE(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0117).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+ Запрос количества параметров телеметрии
    public void CMD_TELEM_GET_PARAMS_COUNT(String ipAddress, int port ) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0118).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Ответ на запрос о количестве параметров телеметрии.
    public void CMD_TELEM_PARAMS_COUNT(String ipAddress, int port, short telemCount) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[22];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0119).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] telemCount1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putShort(telemCount).array();



            System.arraycopy(telemCount1, 0, data, 19, 2);





            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Запрос имени и типа данных (размерности) указанного параметра телеметрии.
    public void CMD_TELEM_GET_PARAM_NAME(String ipAddress, int port, short paramN) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x011A).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] paramN1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(paramN).array();

            System.arraycopy(paramN, 0, data, 19, 2);
            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Запрос параметров установленного пресета #N (номер пресета: от 1 до 5 в текущей версии ПО САУ).
    public void CMD_FC_TELEM_READ_CONFIG(String ipAddress, int port, int presetN) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0101).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            data[19] = (byte)(presetN);




            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Записать все установленные параметры в EEPROM коптера.
    public void CMD_TELEM_SAVE_CONFIG(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0104).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Ответ на предстартовую проверку.
    public void CMD_NAV_PRE_START_ANSWER(String ipAddress, int port, float preStartErrBitMask) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0106).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] preStartErrBitMask1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(preStartErrBitMask).array();

            System.arraycopy(preStartErrBitMask1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Ответ на команду запуска двигателей.
    public void CMD_NAV_MOTORS_ON_ANSWER(String ipAddress, int port, float preStartErrBitMask) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010A).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] preStartErrBitMask1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(preStartErrBitMask).array();

            System.arraycopy(preStartErrBitMask1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Остановиться и Зафиксировать текущую позицию. Если выполнялось задание или какая-то команда ее выполнение приостанавливается, чтобы их продолжить требуется
// выполнить команду продолжить выполнение команды или приход новой команды управления.
    public void CMD_NAV_STOP_MOTION(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010C).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Продолжить выполнение активной задачи.
    public void CMD_NAV_CONTINUE_MOTION(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x010D).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Задать режим управления аппаратом при слежении за объектом по информации с модуля обработки информации по изображению с видеокамер.
    public void CMD_NAV_SET_CONTROL_MODE(String ipAddress, int port, float paramA, float paramB) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[28];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0113).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] paramA1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(paramA).array();
            byte[] paramB2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(paramB).array();

            System.arraycopy(paramA1, 0, data, 19, 4);
            System.arraycopy(paramB2, 0, data, 23, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Параметры режима следования за меткой ("FollowMe").
    public void CMD_NAV_FOLLOW_ME_PARAMS(String ipAddress, int port, byte followMeMode, float followMeDistance, float followMeAltitude) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[29];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01A1).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            data[19] = (byte)(followMeMode & 0x01A1);
            byte[] followMeDistance1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(followMeDistance).array();
            byte[] followMeAltitude2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(followMeAltitude).array();

            System.arraycopy(followMeDistance1, 0, data, 19, 4);
            System.arraycopy(followMeAltitude2, 0, data, 23, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Запросить время и дату по GNSS (с учётом временного пояса) автоматического запуска миссии.
    public void CMD_NAV_GET_MISS_EXEC_DTIME(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01A4).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Включить режим ARM.
    public void CMD_ARM(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x002E).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Включить/выключить прямой "прозрачный" режим работы с GPS/Glonass приёмником.
    public void CMD_GPS_PASSTHROUGH(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0010).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Выпустить шасси.
    public void CMD_RETRAC_ON(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0011).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Убрать шасси.
    public void CMD_RETRAC_OFF(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0012).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Применить новое магнитное склонение.
    public void CMD_MAG_ACCEPT_NEW_DECL(String ipAddress, int port, float declination) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0013).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] declination1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(declination).array();

            System.arraycopy(declination1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Применить новое магнитное склонение.
    public void CMD_MAG_ACCEPT_NEW_INCL(String ipAddress, int port, float inclination) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0014).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] inclination1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(inclination).array();

            System.arraycopy(inclination1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Постановка на "предохранитель". Либо снятие с "предохранителя".
//Может использоваться для исключения случайного сброса опасного груза, выстрела, подрыва и т.п.
    public void CMD_GUARD_SET_STATE(String ipAddress, int port, int mode) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0019).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(mode & 0x0019);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Остановить работу с SD-картой. Обычно выполняется перед выключением питания. Актуально для гарантированного сохранения логов.
    public void CMD_SD_WORK_STOP(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001A).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Выполнить команду, закреплённую за многофункциональной кнопкой.
    public void CMD_EXEC_SWITCH_N(String ipAddress, int port, int count) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001B).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(count & 0x001B);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить заданные углы наклона дрона в ручном режиме.
    public void CMD_SET_MAN_TARGET_ANGLES(String ipAddress, int port, float setPitchAngle, float setRollAngle) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[28];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001E).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setPitchAngle1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setPitchAngle).array();
            byte[] setRollAngle2 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setRollAngle).array();

            System.arraycopy(setPitchAngle1, 0, data, 19, 4);
            System.arraycopy(setRollAngle2, 0, data, 23, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Использовать или нет альтернативный инерциальный алгоритм (или модуль) в математических расчётах САУ.
    public void CMD_USE_IMU2(String ipAddress, int port, int state) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001F).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(state & 0x001F);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Выключить или включить управление дроном с пульта RC.
    public void CMD_RC_USE(String ipAddress, int port, int state) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0020).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(state & 0x0020);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Перезагрузить полётный контроллер (аналогично нажатию кнопки RESET).
    public void CMD_SYSTEM_RESET(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0006).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Начать или остановить процесс калибровку компасов.
    public void CMD_CALIBRATE_MAG(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0007).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Калибровка горизонта акселерометров.
    public void CMD_CALIBRATE_ACC(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0008).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить битовую маску активности моторов аппарата.
    public void CMD_MOTORS_ACTIVE_STATE(String ipAddress, int port, float bitMask) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0009).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] bitMask1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(bitMask).array();

            System.arraycopy(bitMask1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Программирование знакогенератора микросхемы OSD.
    public void CMD_OSD_WRITE_ALL_CHARS(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0008).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Отобразить на экран все символы знакогенератора микросхемы OSD.
    public void CMD_OSD_SHOW_ALL_CHARS(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x000C).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Отформатировать карту uSD. Актуально только если активен флаг наличия и работы карты.
    public void CMD_SD_FORMAT(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x000D).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Получить информацию о карте uSD обычным консольным текстовым сообщением (объем, свободно, занято).
    public void CMD_SD_INFO(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x000E).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Получить список файлов и информацию о карте uSD обычным консольным текстовым сообщением.
    public void CMD_SD_FILES_LIST(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x000F).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //-Ответ на запрос об общем количестве параметров настройки САУ.
    public void CMD_CONFIG_PARAMS_COUNT(String ipAddress, int port, short configTotalParamsCount, short crcA, short crcB, float cpuSerialNo2, float cpuSerialNo1, float cpuSerialNo0) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[38];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x011D).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] configTotalParamsCount1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(configTotalParamsCount).array();
            byte[] crcA2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(crcA).array();
            byte[] crcB3 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(crcB).array();
            byte[] cpuSerialNo24 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(cpuSerialNo2).array();
            byte[] cpuSerialNo15 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(cpuSerialNo1	).array();
            byte[] cpuSerialNo06 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(cpuSerialNo0).array();

            System.arraycopy(configTotalParamsCount1, 0, data, 19, 2);
            System.arraycopy(crcA2, 0, data, 21, 2);
            System.arraycopy(crcB3, 0, data, 23, 2);
            System.arraycopy(cpuSerialNo24, 0, data, 25, 4);
            System.arraycopy(cpuSerialNo15, 0, data, 29, 4);
            System.arraycopy(cpuSerialNo06, 0, data, 33, 4);
            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Запрос блока значений параметров конфигурации САУ.
    public void CMD_CONFIG_GET_PARAMS_VALUE(String ipAddress, int port, short configReadParamFromNum,short configReadParamCountToRead) {

        // Обновляем текущее время
        try {
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0120).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];







            // Добавляем float doAltitude (4 байта)
            byte[] configReadParamFromNum1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(configReadParamFromNum).array();
            byte[] configReadParamCountToRead1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(configReadParamCountToRead).array();




            System.arraycopy(configReadParamFromNum1, 0, data, 19, 2);
            System.arraycopy(configReadParamCountToRead1, 0, data, 21, 2);






            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    public void CMD_CONFIG_SET_PARAMS_VALUE(String ipAddress, int port, short numParam, short countParam, float param ) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[27];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0122).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            byte[] confNum = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numParam).array();
            data[19] = confNum[0];
            data[20] = confNum[1];

            byte[] confCount = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) countParam).array();
            data[21] = confCount[0];
            data[22] = confCount[1];

            byte[] originLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putFloat(param).array();
            data[23] = originLat1[0];
            data[24] = originLat1[1];
            data[25] = originLat1[2];
            data[26] = originLat1[3];


            //  System.arraycopy(originLat1, 0, data, 19, 8);
            // System.arraycopy(originLon2, 0, data, 27, 8);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Сохранить текущий набор параметров из ОЗУ САУ в EEPROM (или другую энергонезависимую память).
    public void CMD_CONFIG_SAVE_TO_EEPROM(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0123).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Восстановить изначальные"заводские" параметры конфигурации САУ.
    public void CMD_CONFIG_FACTORY_RELOAD(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0124).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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

    //+Сколько сделать фотографий фотокамерой либо доп. управление фотокамерой (вкл-выкл фотоаппарата и т.п.)
    public void CMD_PHOTO_CMD(String ipAddress, int port, int photoCnt) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0040).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)





            data[19] = (byte)(photoCnt & 0x0040);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить интервал между фото (в миллисекундах)
    public void CMD_PHOTO_SET_DELTA_TIME(String ipAddress, int port, float photoInterval) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0041).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] photoInterval1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(photoInterval).array();

            System.arraycopy(photoInterval1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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



    public void CMD_PHOTO_SET_PITCH_ABS_ANGLE(String ipAddress, int port, int pitchCam1, int pitchCam2) {

        try {

            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[25];
            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0079).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];
            data[19] = (byte) 0x05;
            data[20] = (byte) 0x0E;


            byte[] photoInterval1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) pitchCam1).array();

            byte[] photoInterval2 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) pitchCam2).array();


            System.arraycopy(photoInterval1, 0, data, 21, 2);


            System.arraycopy(photoInterval2, 0, data, 23, 2);




            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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


    public void CMD_PHOTO_SET_ABS_ZOOM(String ipAddress, int port, byte[] zoom) {

        try {

            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];
            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0079).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];
            data[19] = (byte) 0x03;
            data[20] = (byte) 0x0F;
            data[21] = zoom[0];
            data[22] = zoom[1];


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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















    //-Запрос конфигурации и текущего состояния LPS.
    public void CMD_LPS_DATA_GET(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01EA).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установка параметров работы LPS.
    public void CMD_LPS_DATA_SET(String ipAddress, int port, double originLat, double originLon, float originAlt, float originHeading) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[44];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x001E).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] originLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(originLat).array();
            byte[] originLon2 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(originLon).array();
            byte[] originAlt3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(originAlt).array();
            byte[] originHeading4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(originHeading).array();

            System.arraycopy(originLat1, 0, data, 19, 8);
            System.arraycopy(originLon2, 0, data, 27, 8);
            System.arraycopy(originAlt3, 0, data, 35, 4);
            System.arraycopy(originHeading4, 0, data, 39, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить целевой курс самолёта (0 - север, +90 - восток, -90 (или 270) - запад и т.п.).
    public void CMD_FC_SET_HOLD_HEADING(String ipAddress, int port, float setHeading) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F0).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHeading).array();

            System.arraycopy(setHeading1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Добавить дельту к текущему целевому курсу самолёта.
    public void CMD_FC_ADD_HOLD_HEADING(String ipAddress, int port, float addHeading) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F1).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] addHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(addHeading).array();

            System.arraycopy(addHeading1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить целевую высоту самолёта (относительно точки взлёта).
    public void CMD_FC_SET_HOLD_ALTITUDE(String ipAddress, int port, float setAltitude	) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F2).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setAltitude1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setAltitude	).array();

            System.arraycopy(setAltitude1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Добавить дельту к целевой высоте самолёта (минусовое значение - снизиться).
    public void CMD_FC_ADD_HOLD_ALTITUDE(String ipAddress, int port, float addAltitude) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F3).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] addAltitude1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(addAltitude).array();

            System.arraycopy(addAltitude1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Переключиться в режим "ORBIT" (лететь по окружности).
    public void CMD_FC_SET_HOLD_ORBIT(String ipAddress, int port, double targetLat, double targetLon, float targetAlt, float radius) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[44];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F4).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] targetLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(targetLat).array();
            byte[] targetLon2 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(targetLon).array();
            byte[] targetAlt3 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(targetAlt).array();
            byte[] radius4 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(radius).array();

            System.arraycopy(targetLat1, 0, data, 19, 8);
            System.arraycopy(targetLon2, 0, data, 27, 8);
            System.arraycopy(targetAlt3, 0, data, 35, 4);
            System.arraycopy(radius4, 0, data, 39, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //---!Передача RTCM-пакета в GPS/GLONASS приёмник, подключенный к UART-порту.
    public void CMD_RTK_RTCM_DATA(String ipAddress, int port, short len, char buf) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01D0).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)




            byte[] len1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(len).array();
            data[20] = (byte)(buf);

            System.arraycopy(len1, 0, data, 20, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Передача NMEA-строки в GPS/GLONASS приёмник, подключенный к UART-порту.
    public void CMD_NMEA_CMD_STR(String ipAddress, int port, short len, char buf) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01D1).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)




            byte[] len1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(len).array();
            data[20] = (byte)(buf);

            System.arraycopy(len1, 0, data, 20, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //---!"Прозрачная" работа с UART6-портом.
    public void CMD_UART6_AUX_1(String ipAddress, int port, short len, char buf) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01D6).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)




            byte[] len1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(len).array();
            data[20] = (byte)(buf);

            System.arraycopy(len1, 0, data, 20, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //---!"Прозрачная" передача команды в ГОЭС, которая подключенна к UART-порту.
    public void CMD_TO_GOES(String ipAddress, int port, short len, char buf) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[23];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01D7).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)




            byte[] len1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(len).array();
            data[20] = (byte)(buf);

            System.arraycopy(len1, 0, data, 20, 2);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Команда в модуль АОП, который подключенн к PWM-порту.
    public void CMD_AOP_EXEC(String ipAddress, int port, short uS_cmd) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[22];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01E9).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] uS_cmd1 = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(uS_cmd).array();

            System.arraycopy(uS_cmd1, 0, data, 19, 2);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Придерживаться указанной воздушной скорости.
    public void CMD_FC_SET_HOLD_AIR_SPEED(String ipAddress, int port, float setAirSpeed) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F5).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setAirSpeed1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setAirSpeed).array();

            System.arraycopy(setAirSpeed1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Активировать режим автовзлёта.
    public void CMD_FC_SET_AP_TAKEOFF(String ipAddress, int port) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[20];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F6).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Активировать режим калибровки вектора сноса (полёт по кругу для получения поправки на ветер).
    public void CMD_FC_WIND_HEADING_AND_SPEED_CALIB(String ipAddress, int port, float getWindSpeedCirclesCnt) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F1).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] getWindSpeedCirclesCnt1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(getWindSpeedCirclesCnt).array();

            System.arraycopy(getWindSpeedCirclesCnt1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Придерживаться заданной горизонтальной скорости (по GNSS).
    public void CMD_FC_SET_HOLD_HORIZ_SPEED(String ipAddress, int port, float setHorizSpeed) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F8).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setHorizSpeed1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHorizSpeed).array();

            System.arraycopy(setHorizSpeed1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установить целевой вектор скорости самолёта (0 - север, +90 - восток, -90 (или 270) - запад и т.п.).
    public void CMD_FC_AP_SET_HOLD_HEADING(String ipAddress, int port, float setHeading) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01F9).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] setHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(setHeading).array();

            System.arraycopy(setHeading1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Добавить дельту к текущему целевому вектору скорости самолёта.
    public void CMD_FC_AP_ADD_HOLD_HEADING(String ipAddress, int port, float addHeading) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[24];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01FA).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)
            byte[] addHeading1 = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(addHeading).array();

            System.arraycopy(addHeading1, 0, data, 19, 4);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Выполнить команду "Выбросить парашют".
    public void CMD_FC_AP_RUN_PARACHUTE(String ipAddress, int port, int cmdParachure) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[21];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x01FB).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            // Добавляем float doAltitude (4 байта)

            data[19] = (byte)(cmdParachure & 0x01FB);



            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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
    //+Установка параметров работы LPS.
    public void CMD_SET_DAFAULT_COORD(String ipAddress, int port, double originLat, double originLon) {

        try {
            // Обновляем текущее время
            now = System.currentTimeMillis();

            byte[] data = new byte[44];

            // Заголовки
            data[0] = (byte) 'A';
            data[1] = (byte) 'C';
            data[2] = (byte) '5';

            // Размер пакета (без первых 3 байт)
            short packetSize = (short) (data.length - 3);
            byte[] sizeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(packetSize).array();
            data[3] = sizeBytes[0];
            data[4] = sizeBytes[1];

            // Номер пакета
            byte[] packetNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) numberPasceg).array();
            data[5] = packetNumberBytes[0];
            data[6] = packetNumberBytes[1];

            // Идентификатор отправителя
            byte[] senderIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x4FFF).array();
            data[7] = senderIdBytes[0];
            data[8] = senderIdBytes[1];

            // Идентификатор получателя
            byte[] receiverIdBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0FFF).array();
            data[9] = receiverIdBytes[0];
            data[10] = receiverIdBytes[1];

            // Время с эпохи
            long elapsedMillis = now - epoch;
            byte[] timeBytesFull = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(elapsedMillis).array();
            // Берем последние 4 байта времени
            data[11] = timeBytesFull[4];
            data[12] = timeBytesFull[5];
            data[13] = timeBytesFull[6];
            data[14] = timeBytesFull[7];

            // Номер команды
            byte[] commandNumberBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) (numberPasceg + 1)).array();
            data[15] = commandNumberBytes[0];
            data[16] = commandNumberBytes[1];

            // Тип команды (0x010A)
            byte[] commandTypeBytes = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 0x0122).array();
            data[17] = commandTypeBytes[0];
            data[18] = commandTypeBytes[1];

            byte[] confNum = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 2221).array();
            data[19] = confNum[0];
            data[20] = confNum[1];

            byte[] confCount = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort((short) 5).array();
            data[21] = confCount[0];
            data[22] = confCount[1];

            byte[] originLat1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(originLat).array();
            data[23] = originLat1[0];
            data[24] = originLat1[1];
            data[25] = originLat1[2];
            data[26] = originLat1[3];
            data[27] = originLat1[4];
            data[28] = originLat1[5];
            data[29] = originLat1[6];
            data[30] = originLat1[7];

            byte[] originLon1 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(originLon).array();
            data[31] = originLon1[0];
            data[32] = originLon1[1];
            data[33] = originLon1[2];
            data[34] = originLon1[3];
            data[35] = originLon1[4];
            data[36] = originLon1[5];
            data[37] = originLon1[6];
            data[38] = originLon1[7];



            byte[] origAlt = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat((short) (315)).array();
            data[39] = origAlt[0];
            data[40] = origAlt[1];
            data[41] = origAlt[2];
            data[42] = origAlt[3];

          //  System.arraycopy(originLat1, 0, data, 19, 8);
           // System.arraycopy(originLon2, 0, data, 27, 8);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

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