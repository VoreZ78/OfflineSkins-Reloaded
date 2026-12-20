package vorez.mods.skins.share.chunking;

import java.util.UUID;

/**
 * @param transferId unique transfer identifier (e.g. skin owner UUID)
 * @param index  chunk position
 * @param totalChunks  amount of chunks
 * @param data byte data
 **/
public record ChunkingUtils(UUID transferId, int index, int totalChunks, byte[] data) { }
