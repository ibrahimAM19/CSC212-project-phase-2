public class Driver extends Person implements IDriver{
    private  String vehiclePlate;
    private  VehicleType vehicleType;

    public Driver(int id, String name, String phoneNumber,
                  String vehiclePlate, VehicleType vehicleType) {

        super(id, name, phoneNumber);

       
        validateVehiclePlate(vehiclePlate);
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

 	public void validateVehiclePlate(String vehiclePlate) {
		int len = vehiclePlate.length();
		//check length
		if (len != 7) throw new IllegalArgumentException();
		// check the first 3 letter

		for(int i =0; i<3;i++) {
			char letter  = vehiclePlate.charAt(i);
			if ( !(Character.isAlphabetic(letter) && Character.isUpperCase(letter)))
				 throw new IllegalArgumentException();
		}
		// check digit
		for(int i =3; i<7;i++) {
			char letter  = vehiclePlate.charAt(i);
			if ( !(Character.isDigit(letter)))
				 throw new IllegalArgumentException();
		}
    }
    @Override
    public String getVehiclePlate() {
        return vehiclePlate;
    }

    @Override
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    @Override
    public int compareTo(IDriver other) {
        if ( this.id > other.getId() )
            return 1;
        else if ( this.id < other.getId() )
            return -1;
        return 0;
    }

    @Override
    public String toString() {
        return super.toString()
             + ", Vehicle Plate: " + vehiclePlate
             + ", Vehicle Type: " + vehicleType;
    }
}

