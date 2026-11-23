// 1 remove driver from all driver indexs
        driversById.removeKey(driverId);
        driversById.findKey(driverId);
        IDriver d = driversById.retrieve();
        driversByPlate.removeKey(d.getVehiclePlate());
        removeFromNestedTree(driversByVehicleType,d.getVehicleType(),driverId);
        
      
        LinkedList<IRide> l = ridesById.inOrder();
        l.findFirst();
        while (l.last()) { 
            IRide r = l.retrieve();
            if ( r.getDriver().equals(d) ){
                // remove from rides indexs
                ridesById.removeKey(r.getRideId());
                removeFromNestedTree(ridesByPickupLocation,r.getPickupLocation(),r.getRideId());
                removeFromNestedTree(ridesByPickupTime,r.getTimeSlot().getStart(),r.getRideId());
                // remove from every sechdula
                // if the ride is private add it to the linkedkist
                // if it is shared get the participants and add them to the linkedlist
                // then loop through the linked list and remove the ride from the schedule
                LinkedList<IRider> riders = new LinkedList<>();
                if ( r instanceof IPrivateRide){
                    IPrivateRide pr = (IPrivateRide) r;
                    riders.insert(pr.getRider());
                    }
                else{
                    ISharedRide sr = (ISharedRide) r;
                    riders = sr.getParticipants();
                }
                while (riders.last()){
                        IRider rider = riders.retrieve();
                        rider.getSchedule().removeKey(r.getTimeSlot());
                        riders.findNext();
                    }
                    IRider rider = riders.retrieve();
                        rider.getSchedule().removeKey(r.getTimeSlot());
                        riders.findNext();
            }
            l.findNext();
        }
        // repate for the last ride
         IRide r = l.retrieve();
            if ( r.getDriver().equals(d) ){
                // remove from rides indexs
                ridesById.removeKey(r.getRideId());
                removeFromNestedTree(ridesByPickupLocation,r.getPickupLocation(),r.getRideId());
                removeFromNestedTree(ridesByPickupTime,r.getTimeSlot().getStart(),r.getRideId());
                // remove from every sechdula
                // if the ride is private remove from the rider schedule
                LinkedList<IRider> riders = new LinkedList<>();
                if ( r instanceof IPrivateRide){
                    IPrivateRide pr = (IPrivateRide) r;
                    riders.insert(pr.getRider());
                    }
                else{
                    ISharedRide sr = (ISharedRide) r;
                    riders = sr.getParticipants();
                }
                while (riders.last()){
                        IRider rider = riders.retrieve();
                        rider.getSchedule().removeKey(r.getTimeSlot());
                        riders.findNext();
                    }
                    IRider rider = riders.retrieve();
                        rider.getSchedule().removeKey(r.getTimeSlot());
                        riders.findNext();

        }
           return true;
    }