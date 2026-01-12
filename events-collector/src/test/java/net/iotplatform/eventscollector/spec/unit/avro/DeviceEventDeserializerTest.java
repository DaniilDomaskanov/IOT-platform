package net.iotplatform.eventscollector.spec.unit.avro;

import net.iotplatform.avro.DeviceEvent;
import org.apache.avro.io.*;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.avro.specific.SpecificDatumWriter;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import static org.assertj.core.api.Assertions.assertThat;


@ExtendWith(MockitoExtension.class)
public class DeviceEventDeserializerTest {


    @Test
    public void shouldSerializeAndDeserializeDeviceEvent() throws Exception {
        // given
        DeviceEvent original = new DeviceEvent("device1IFDSFSFG",
                "device1", 11213L, "Android", "Running Os....");
        // when
        byte[] bytes = serializeToAvro(original);
        DeviceEvent deserialized = deserializeFromAvro(bytes);

        // then
        assertThat(deserialized.getDeviceId()).isEqualTo(original.getDeviceId());
        assertThat(deserialized.getEventId()).isEqualTo(original.getEventId());
    }

    private byte[] serializeToAvro(DeviceEvent event) throws Exception {
        SpecificDatumWriter<DeviceEvent> writer = new SpecificDatumWriter<>(DeviceEvent.class);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(outputStream, null);
        writer.write(event, encoder);
        encoder.flush();
        return outputStream.toByteArray();
    }

    private DeviceEvent deserializeFromAvro(byte[] bytes) throws Exception {
        SpecificDatumReader<DeviceEvent> reader = new SpecificDatumReader<>(DeviceEvent.class);
        Decoder decoder = DecoderFactory.get().binaryDecoder(bytes, null);
        return reader.read(null, decoder);
    }
}


