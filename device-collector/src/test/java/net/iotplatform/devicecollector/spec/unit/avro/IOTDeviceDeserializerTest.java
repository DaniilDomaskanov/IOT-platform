package net.iotplatform.devicecollector.spec.unit.avro;

import net.iotplatform.avro.v2.DeviceId;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.Decoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.avro.specific.SpecificDatumWriter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;


@ExtendWith(MockitoExtension.class)
public class IOTDeviceDeserializerTest {


    @Test
    @DisplayName("Serialize and deserialize device")
    public void givenDevice_whenSerialize_thenDeserializeCorrectly() throws Exception {
        // given
        DeviceId original = new DeviceId("device1",
                "Sensor", 11213L, "Meta information");
        // when
        byte[] bytes = serializeToAvro(original);
        DeviceId deserialized = deserializeFromAvro(bytes);

        // then
        assertThat(deserialized.getDeviceId()).isEqualTo(original.getDeviceId());
        assertThat(deserialized.getDeviceType()).isEqualTo(original.getDeviceType());
    }

    private byte[] serializeToAvro(DeviceId event) throws Exception {
        SpecificDatumWriter<DeviceId> writer = new SpecificDatumWriter<>(DeviceId.class);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(outputStream, null);
        writer.write(event, encoder);
        encoder.flush();
        return outputStream.toByteArray();
    }

    private DeviceId deserializeFromAvro(byte[] bytes) throws Exception {
        SpecificDatumReader<DeviceId> reader = new SpecificDatumReader<>(DeviceId.class);
        Decoder decoder = DecoderFactory.get().binaryDecoder(bytes, null);
        return reader.read(null, decoder);
    }
}


