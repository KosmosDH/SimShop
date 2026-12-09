package model;

/** Продажа вместе с её порядковым номером в журнале. */
public record SaleEntry(int number, SimSale sale) { }
