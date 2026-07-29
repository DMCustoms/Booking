package com.dmcustoms.app.exception;

public class RoomAlreadyBookedException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public RoomAlreadyBookedException() {
		super("This room is already booked");
	}

}
