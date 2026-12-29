package destiny.null_ouroboros.client.render.fracture;

import destiny.null_ouroboros.server.fracture.FractureLocation;

public class FractureToRemove {
    public FractureLocation location;
    public int ticker;

    public FractureToRemove(FractureLocation location, int ticker) {
        this.location = location;
        this.ticker = ticker;
    }
}
