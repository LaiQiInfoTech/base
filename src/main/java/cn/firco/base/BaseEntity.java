package cn.firco.base;

import java.time.OffsetDateTime;

public interface BaseEntity {
    String getUuid();

    void setUuid(String uuid);

    String getKey();

    void setKey(String key);

    OffsetDateTime getCreatedTime();

    void setCreatedTime(OffsetDateTime createdTime);

    OffsetDateTime getUpdatedTime();

    void setUpdatedTime(OffsetDateTime updatedTime);

    Status getStatus();

    void setStatus(Status status);

    Result<Void> check();
}
