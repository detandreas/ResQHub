# Changes

## Classes

### DisasterEvent -> Disaster

**Fields**

```java
private Integer id;
private String title;
private LocalDateTime reportedDate;
private DisasterType type;
private double latitude;
private double longitude;
private String city;
private String country;
private String description;
```

**Methods**

```java
// getters and setters for all fields: public
```

### Need

**Fields**

```java
private Integer id;
private String title;
private String unit;
private Category category;
private double requiredQuantity;
private String deliveryLocation;
private List<TimeSlot> availableSlots;
private String description;
private Integer orgId;
private Integer disasterId;
private String disasterTitle;
private DisasterType disasterType;
private String organizationName;
private double receivedQuantity;
private double pendingQuantity;
```

**Methods**

```java
public double getRemainingQuantity()
public int getReceivedPercent()
public String getStatus()
// getters and setters for all fields: public
```

### Organization

**Fields**

```java
private Integer id;
private String name;
private String email;
private String phone;
private String address;
private String workingHours;
```

**Methods**

```java
// getters and setters for all fields: public
```

### User

**Fields**

```java
private Integer id;
private String firstname;
private String lastname;
private String username;
private String email;
private String phone;
private String address;
private String role;
private Integer organizationId;
```

**Methods**

```java
public boolean isOrganizationRepresentative()
// getters and setters for all fields: public
```

### TimeSlot `(new class)`

**Fields**

```java
private Integer id;
private LocalDateTime dateTime;
private Integer needId;
```
**Methods**

```java
// getters and setters for all fields: public
```
