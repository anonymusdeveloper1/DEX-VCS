package core;

import core.hasher.Hasher;
import core.hasher.JavaHasher;
import exceptions.DexException;
import utils.DexDirectories;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ObjectStore {

    private final Path dex;
    private final Hasher hasher;
    private final Path objectStore;

    public ObjectStore(Path dex) {
        this.dex = dex;
        this.hasher = new JavaHasher();
        this.objectStore = this.dex.resolve(DexDirectories.OBJECTS_STORE);
    }

    public String hash(byte[] data){
        return this.hasher.hash(data);
    }

    public Path getObjectStorePath() {
        return this.objectStore;
    }

    public void save(String name, String data){
        Path objectStore = this.dex.resolve(DexDirectories.OBJECTS_STORE);
        if (Files.exists(objectStore.resolve(name))){
            return;
        }
        try {
            Path target = objectStore.resolve(name);
            Files.writeString(target, data);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public void copy(Path source, String hash){
        Path objectStore = this.dex.resolve(DexDirectories.OBJECTS_STORE);
        if (!Files.exists(objectStore)){
            throw new DexException("The objects folder doesnt exist, try: dex init");
        }
        if (Files.exists(objectStore.resolve(hash))){
            return;
        }
        try {
            Path target = objectStore.resolve(hash);
            Files.copy(source, target);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public byte[] load(String hash){
        Path objectStore = this.dex.resolve(DexDirectories.OBJECTS_STORE);
        if (!Files.exists(objectStore)){
            throw new DexException("The objects folder doesnt exist, try: dex init");
        }
        try {
            return Files.readAllBytes(objectStore.resolve(hash));
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }


    public void init() {
        Path objectStore = this.dex.resolve(DexDirectories.OBJECTS_STORE);
        if (Files.exists(objectStore)){
            throw new DexException("Objects directory already exists.");
        }
        try {
            Files.createDirectory(objectStore);
        }catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }
}
