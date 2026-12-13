package legendaryhulls;

/** Short personal requests; requirements and transaction details are shown separately. */
public final class HeroUpgradeText {
    private HeroUpgradeText(){}
    public static String reason(int captain) {
        switch(captain) {
            case 1:return "I keep finding targets I can reach but can't finish. I'd like to do something about that.";
            case 2:return "The accounts are getting longer. I need more guns to settle them.";
            case 6:return "I've been working on a larger frame. The jump is the part I want to keep.";
            case 7:return "Holt can hold them. Give me a larger ship and I'll make sure they can't get away.";
            case 8:return "Esme shouldn't have to wait for me to catch up. I have a refit in mind.";
            case 18:return "I have an idea for a larger phase ship. Yes, I've checked that the important parts will still fit.";
            case 19:return "The present frame is becoming the limit. I'd like a little more room around the capacitors.";
            case 20:return "We need something that can hold its position when the guns start answering.";
            case 21:return "I don't intend to stop protecting people. I'd like enough ship to stay between them and the shooting.";
            case 22:return "I can move the jump apparatus. A cruiser would give us room to do more with it.";
            case 24:return "The archive needs a larger platform. I have the conversion worked out.";
            case 27:return "A larger frame needn't be a louder one. There are some changes I'd like to make.";
            case 28:return "We've been leaving people waiting because there wasn't room. I'd like that to change.";
            case 29:return "Chen and Mercer are back. It's time I stopped asking them to carry more than I can.";
            case 30:return "I've reached the limits of this frame. The next one will need a few alterations before I trust it.";
            case 31:return "There are jobs the current ship can't finish. I have a larger hull in mind.";
            case 32:return "The others need something solid to form up on. I'd like to give them that.";
            case 33:return "I can keep one more ship alive if I'm not spending every second holding my own together.";
            case 34:return "The pilots are doing their part. I need a carrier that can give them better support.";
            case 35:return "We've outgrown the old routes, and the old ship. I'd like to keep the convoy moving.";
            case 36:return "More space would solve several of our problems. The paperwork can remain much the same.";
            case 37:return "I'd prefer a ship that gives us another way out before we need one.";
            case 38:return "The convoy needs a proper supply ship. I can make one out of the right hull.";
            case 39:return "We've worked through the transfer together. The connection can survive a larger frame.";
            case 40:return "She has checked the link. I have checked the hull. We'd like to proceed.";
            case 41:return "The others are ready to range farther. They still need something to come back to.";
            case 42:return "A larger hunting ground calls for a larger ship. I know what I'd do with one.";
            case 43:return "I'd like more reach without losing the way we fight together.";
            case 44:return "I want to keep the jump. Everything around it could stand to grow a little.";
            case 45:return "We need more room for the guns that keep the small things off our backs.";
            case 47:return HeroUpgrades.completed(captain)<2?"A queen should not be seen in an Enforcer. I have found a Dominator worth gilding.":HeroUpgrades.completed(captain)<3?"The Gilded Viper was a start. A queen needs a flagship, and I know exactly which one.":"A throne needs two, and for once Aurelian agrees with me. Find us an Invictus. Jill and Jack can mind our ships.";
            case 48:return HeroUpgrades.completed(captain)<2?"A baron needs a seat of power. An Eagle, properly fortified, will serve for now.":"The Iron Baron has served. A king's ship is the next step of the plan, and the plan is sound.";
            case 53:return "I can hold a bigger ship as well as I hold this one. Help me find the hull and I'll take the next watch.";
            case 54:return "I've heard of a larger frame with better receivers. I would like to listen from it.";
            case 55:return "A bigger lifeboat means more people through the door. I know which hull I want.";
            case 56:return HeroUpgrades.completed(captain)<2?"A bigger hull can carry more people out. I've found a Dominator worth taking.":"The last lifeboat should be big enough for everyone. There's an Onslaught that will do.";
            case 57:return "I need a ship that can carry more exits with it. I know where to find one.";
            case 58:return "My instruments need a bigger platform. I've found a hull that will carry them.";
            case 59:return "More wings means more people we can bring home. I know which hull I want.";
            case 60:return HeroUpgrades.completed(captain)<2?"I need a ship worthy of the contest. I know the hull.":"The last word should come from a ship that cannot be argued with.";
            case 61:return HeroUpgrades.completed(captain)<2?"My signal wants a bigger transmitter. I've found just the frame.":"One last broadcast, from a ship worth listening to.";
            case 62:return "The paperwork is filed. I need a platform that can deliver it.";
            default:return "I've put together plans for a larger ship. I'd like your help getting the hull.";
        }
    }
}
