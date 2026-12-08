
package com.ledger.journal.application;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import com.ledger.journal.domain.JournalLine;

public class JournalEntryRequestHasher {

    public String hash(CreateJournalEntryCommand command) {

        try {
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
            DataOutputStream dataStream = new DataOutputStream(byteStream);

            dataStream.writeUTF(command.entryDate().toString());
            dataStream.writeUTF(command.description());
            dataStream.writeInt(command.lines().size());

            for (JournalLine line : command.lines()) {
                dataStream.writeUTF(line.accountCode());
                dataStream.writeUTF(
                        line.amount().stripTrailingZeros().toPlainString()
                );
                dataStream.writeUTF(line.direction().name());
            }

            dataStream.flush();

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(byteStream.toByteArray());

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException | IOException exception) {
            throw new IllegalStateException(
                    "Unable to calculate journal entry request hash",
                    exception
            );
        }
    }
}
