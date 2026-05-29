package com.torhristis.astacopter;

import android.content.Context;
import android.widget.Toast;

import com.hoho.android.usbserial.driver.UsbSerialPort;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

public class SystemCommandsUart {

    private final UsbSerialPort serialPort;
    private static int numberPasceg = 0;
    CRC16Calculator crc = new CRC16Calculator();
    private long epoch = 0; // время эпохи, например 1970-01-01
    private long now; // текущее время

    public SystemCommandsUart(UsbSerialPort serialPort) {
        this.serialPort = serialPort;
    }

    public void CMD_TELEM_ENABLE(int bitmask) {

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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //+Отключить передачу телеметрии.

    public void CMD_TELEM_DISABLE() {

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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //+ взлет
    public boolean CMD_NAV_TAKE_OFF(float doAltitude) {
        now = System.currentTimeMillis();

        byte[] data = new byte[23];

        // Обновляем текущее время
        now = System.currentTimeMillis();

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


        try {
            serialPort.write(crcData, 200);  // void, исключения ловим
        } catch (IOException e) {
            //     Toast.makeText(context, "IOException при записи в порт: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }

        //   Toast.makeText(context, "Пакет отправлен успешно", Toast.LENGTH_SHORT).show();
        return true;
    }

    //+ поправка угла азимута
    public void CMD_SET_OPTIC_FLOW_MAG_CORRECTOR(float deltaAngle) {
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
        try {
            serialPort.write(crcData, 200);  // void, исключения ловим
        } catch (IOException e) {

        }
            // Увеличиваем счетчик пакетов
            numberPasceg++;

    }

    //+Перезагрузить полётный контроллер (аналогично нажатию кнопки RESET).
    public void CMD_SYSTEM_RESET(Context context) {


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
        try {
            serialPort.write(crcData, 1000);  // void, исключения ловим
        } catch (IOException e) {
            Toast.makeText(context, "IOException при записи в порт: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
// Увеличиваем счетчик пакетов
        numberPasceg++;
        Toast.makeText(context, "Пакет отправлен успешно", Toast.LENGTH_SHORT).show();

    }

    public boolean CMD_NAV_WRITE_POINT(short pointsCount, short pointN, byte[] pointData) {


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

        //   System.arraycopy(pointData, 0, data, 24, 79);
        int lengthToCopy = Math.min(pointData.length, 79);
        System.arraycopy(pointData, 0, data, 23, lengthToCopy);

// Если pointData короче 79, заполнить оставшиеся байты нулями
        if (lengthToCopy < 79) {
            Arrays.fill(data, 24 + lengthToCopy, 24 + 79, (byte) 0);
        }


        // Вычисляем CRC по всему массиву
        byte[] crcData = crc.CalculateSimpleChecksum(data);

        try {
            serialPort.write(crcData, 200);  // void, исключения ловим
        } catch (IOException e) {
            //         Toast.makeText(context, "IOException при записи в порт: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }

        numberPasceg++;
//            Toast.makeText(context, "Пакет отправлен успешно", Toast.LENGTH_SHORT).show();
        return true;

    }

    public void CMD_PHOTO_SET_ABS_ZOOM(byte[] zoom, Context context) {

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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void CMD_PHOTO_SET_PITCH_ABS_ANGLE(int pitchCam1, int pitchCam2, Context context) {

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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void CMD_GET_DEVICE_INFO() {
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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void CMD_FC_TELEM_READ_CONFIG(int presetN) {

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
            data[19] = (byte) (presetN);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+посадка
    public void CMD_NAV_TO_LAND(float groundAlt, float speedDecAltitude, float altVel, float endVel) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    //+Отформатировать карту uSD. Актуально только если активен флаг наличия и работы карты.
    public void CMD_SD_FORMAT() {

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

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+Сменить принцип управления дроном (ручной/автоматический/миссия и т.п.)
    public void CMD_SET_NAV_MODE(int mode) {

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


            data[19] = (byte) (mode & 0x001D);


            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+Использовать или нет модуль ГНСС.
    public void CMD_GNSS_USE(int state) {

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


            data[19] = (byte) (state);

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;

            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+	Начать выполнять задание с указанной точки (загрузить параметры указанной точки, как целевой в текущем исполняемом задании)
    public void CMD_NAV_EXEC_POINT(short pointN) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void CMD_SET_DAFAULT_COORD(double originLat, double originLon) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+	Удалить полетное задание (очистить память САУ).
    public void CMD_NAV_CLEAR_WP() {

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

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+Запрос общего количества точек в загруженном сейчас в САУ полётном задании.
    public void CMD_NAV_GET_WP_COUNT() {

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

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //-Установить вектор скорости движения аппарата относительно системы координат аппарата dVx, dVy, dVz на заданное время =t (в мс) от момента прихода команды (время ограничено TMAX=10сек).
    public void CMD_NAV_SET_MOVE(float dVx, float dVy, float dVz, int timeToMove) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+	Стоп Двигателей (отключает двигатели). Срабатывает по 3 последовательным командам, между ними не должно быть других команд!
    public void CMD_NAV_MOTORS_OFF() {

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

            // Вычисляем CRC по всему массиву
            byte[] crcData = crc.CalculateSimpleChecksum(data);

            // Увеличиваем счетчик пакетов
            numberPasceg++;
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+Остановиться и Зафиксировать текущую позицию. Если выполнялось задание или какая-то команда ее выполнение приостанавливается, чтобы их продолжить требуется
// выполнить команду продолжить выполнение команды или приход новой команды управления.
    public void CMD_NAV_STOP_MOTION() {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //+Продолжить выполнение активной задачи.
    public void CMD_NAV_CONTINUE_MOTION() {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //-Лететь на точку с координатами GPS (Lat,Lon,alt) с заданными скоростями (hSpeed,vSpeed) без изменения ориентации аппарата по курсу Yaw. Высота указывается относительно точки взлета.
    public void CMD_NAV_SET_TARGET_ABS(double targetLat, double targetLon, float targetAlt, float hSpeedMax, float vSpeedMax) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void CMD_CONFIG_SET_PARAMS_VALUE(short numParam, short countParam, float param) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    }

    //+Сохранить текущий набор параметров из ОЗУ САУ в EEPROM (или другую энергонезависимую память).
    public void CMD_CONFIG_SAVE_TO_EEPROM() {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    }

    //+Запрос блока значений параметров конфигурации САУ.
    public void CMD_CONFIG_GET_PARAMS_VALUE(short configReadParamFromNum,short configReadParamCountToRead) {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    }

    //+Перезагрузить полётный контроллер (аналогично нажатию кнопки RESET).
    public void CMD_SYSTEM_RESET() {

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
            try {
                serialPort.write(crcData, 200);  // void, исключения ловим
            } catch (IOException e) {

            }

        } catch (Exception e) {
            throw new RuntimeException(e);

        }
    }
}

