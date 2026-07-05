/*
 * Copyright 2016 Google Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.devrel.gmscore.tools.apk.arsc;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * Given an arsc file, maps the contents of the file.
 */
public final class BinaryResourceFile implements SerializableResource {

    /**
     * The chunks contained in this resource file.
     */
    private final List<Chunk> chunks = new ArrayList<>(40);

    /**
     * The original byte size of the file used for pre-allocating when writing.
     */
    private final int originalSize;

    public BinaryResourceFile(byte[] buf) {
        ByteBuffer buffer = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
        while (buffer.remaining() > 0) {
            chunks.add(Chunk.newInstance(buffer));
        }
        originalSize = buf.length;
    }

    /**
     * Returns the chunks in this resource file.
     */
    public List<Chunk> getChunks() {
        return chunks;
    }

    /**
     * Add a new sub-chunk to this chunk.
     * @param index The index to insert the new chunk at.
     * @param chunk A new chunk that is allowed here.
     * @throws IndexOutOfBoundsException If the index is out of range (`0 <= index <= size`)
     */
    public void addChunk(int index, Chunk chunk) {
        if (index < 0 || index > chunks.size()) {
            throw new IndexOutOfBoundsException("Cannot insert new chunk out of bounds!");
        }

        chunks.add(index, chunk);
    }

    /**
     * Appends a new sub-chunk to the end of this chunk.
     * @param chunk A new chunk that is allowed here.
     */
    public void appendChunk(Chunk chunk) {
        chunks.add(chunk);
    }

    @Override
    public byte[] toByteArray() {
        return toByteArray((int) (originalSize * 1.1)); // A bit bigger to account for any additions
    }

    @Override
    public void writeTo(GrowableByteBuffer buffer) {
        for (Chunk chunk : chunks) chunk.writeTo(buffer);
    }
}
