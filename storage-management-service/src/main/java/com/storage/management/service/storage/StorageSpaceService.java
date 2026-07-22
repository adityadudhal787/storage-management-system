package com.storage.management.service.storage;

public interface StorageSpaceService {

    long getAvailableSpace();

    long getReservedSpace();

    long getRemainingReservableSpace();

}