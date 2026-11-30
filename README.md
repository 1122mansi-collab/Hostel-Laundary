# Hostel Laundry Pickup Scheduler (AVA-P066)

A Java console application for managing hostel laundry pickups, daily slot limits, waiting queues, order status tracking, service charges, and reports with MySQL persistence via JDBC.

## Overview

Hostel laundry requests often get lost across registers, calls, or chats, leading to overbooked slots, unclear order progress, and manual billing errors. This application gives hostel staff and administrators a structured menu-driven tool to register residents, schedule pickups within daily capacity, track orders from request to delivery, and generate summaries from stored records[cite: 1, 2].

## Key Features

- **Resident Registration:** Register residents with room numbers (such as `B-214`), service categories (`STANDARD`, `PREMIUM`, `MONTHLY_PLAN`), and preferred collection slots (`MORNING`, `AFTERNOON`, `EVENING`), with duplicate room checks[cite: 1, 2].
- **Pickup Scheduling & Waiting Queue:** Create pickup requests (`1` to `50` garments; today or future dates) across three daily slots (`07:00-09:00`, `13:00-15:00`, `18:00-20:00`) with a capacity of `5` pickups per slot (`15` per day), placing overflow requests into a FIFO queue[cite: 1, 2].
- **Cancellation & Promotion:** Cancel orders still at the `REQUESTED` stage and automatically promote the earliest waiting order for that date and slot when a confirmed slot opens up[cite: 1, 2].
- **Order Lifecycle Tracking:** Move orders step-by-step through `REQUESTED` → `COLLECTED` → `WASHING` → `READY` → `DELIVERED`, blocking invalid transitions[cite: 1, 2].
- **Charge Calculation:** Compute order charges from garment quantity, per-garment service rates (`WASH_FOLD` ₹10, `WASH_IRON` ₹15, `IRON_ONLY` ₹6, `DRY_CLEAN` ₹60), and category discounts (`STANDARD` 0%, `PREMIUM` 10%, `MONTHLY_PLAN` 20%)[cite: 1, 2].
- **Reports & Database Persistence:** View resident laundry history with total charges, pending orders, and daily workload reports using Java Streams, backed by MySQL tables[cite: 1, 2].

## Java Concepts & Architecture

The project is organized into `app`, `model`, `service`, `dao`, `exception`, and `util` packages[cite: 1, 2]:

- **OOP:** Abstract `Person` class extended by `Resident`, enums with fields and behaviour (`OrderStatus`, `ServiceType`, `ResidentCategory`, `TimeSlot`), and a `ChargePolicy` interface (`StandardChargePolicy`)[cite: 1, 2].
- **Collections:** `ArrayList` for orders, `Queue` (`LinkedList`) for waiting requests, and `HashMap` for resident lookup and slot booking counts[cite: 1, 2].
- **Exception Handling:** Custom runtime exceptions (`ResidentNotFoundException`, `InvalidOrderException`, `InvalidStatusTransitionException`, `DataAccessException`) and `try-with-resources` blocks[cite: 1, 2].
- **JDBC:** `PreparedStatement` queries, generated key retrieval, SQL schema/sample scripts, and state reload on startup[cite: 1, 2].
- **Streams:** Filtering, sorting, summing, and grouping for resident history, pending orders, and daily workload reports[cite: 1, 2].

## Project Structure

```text
HostelLaundryScheduler/
├── src/
│   ├── app/        # Main.java, MenuHandler.java
│   ├── model/      # Person.java, Resident.java, LaundryOrder.java, enums
│   ├── service/    # LaundryService.java, SlotManager.java, ChargePolicy.java, StandardChargePolicy.java
│   ├── dao/        # ResidentDao.java, OrderDao.java, JDBC implementations
│   ├── exception/  # Custom runtime exceptions
│   └── util/       # DBConnection.java, Validator.java
├── test/           # InMemoryResidentDao.java, InMemoryOrderDao.java, LaundryServiceTest.java, DemoRun.java
├── lib/            # mysql-connector-j.jar
└── sql/            # schema.sql, sample_data.sql
