package model;

// The number of tuna, sharks and empty cells at one turn.
public record Census(int turn, long tuna, long sharks, long empty) {
}
