use revmarket;
create table if not exists `stg_sales_raw` (
        `Invoice ID` varchar(100),
        `Branch` varchar(50),
        `City` varchar(255),
        `Customer` enum('Member','Normal'),
        `Gender` enum('Male','Female'),
        `Product line` varchar(255),
        `Unit price` decimal(12,2),
        `Quantity` int,
        `Tax 5%` decimal(12,2),
        `Total` decimal(12,2),
        `Date` date,
        `Time` time,
        `payment_method` enum('Cash','Credit card','Ewallet'),
        `cogs` decimal(12,2),
        `gross margin percentage` decimal(5,2),
        `gross income` decimal(12,2),
        `Rating` decimal(3,1)
      );


