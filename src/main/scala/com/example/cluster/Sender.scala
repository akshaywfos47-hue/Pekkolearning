package com.example.cluster

import org.apache.pekko.actor.typed.*
import org.apache.pekko.actor.typed.scaladsl.*
import org.apache.pekko.actor.typed.receptionist.*

object Sender {

  sealed trait Command
  case object Start extends Command
  case object Ack extends Command
  private case class ListingResponse(listing: Receptionist.Listing) extends Command

  def apply(): Behavior[Command] =
    Behaviors.setup { ctx =>

      // this line allow to accept replays from reciver .It adapts external messages into your actor’s protocol.
      val adapter = ctx.messageAdapter[Receptionist.Listing](ListingResponse.apply)

      Behaviors.receiveMessage {
        case Start =>
          // ✅ Ask receptionist for receivers , Reciver is object file inside reciver we defined key it matches that key
          //and reciver register it self with that key ,then it matches these 2 will connect
          ctx.system.receptionist ! Receptionist.Find(Receiver.Key, adapter)
          Behaviors.same

        //below line .Listing is from serviceKey class this line tells list the actor ref it matches the reciver.key
        case ListingResponse(Receiver.Key.Listing(refs)) =>
          refs.foreach { ref =>
            ref ! Receiver.Message("Hello from Sender ✅",ctx.self)
          }
          Behaviors.same
        case Ack =>
          println("✅ Message delivered successfully")
          Behaviors.same
      }
    }
}

@main def run(): Unit = {

  val system = ActorSystem(Behaviors.empty, "ClusterSystem")
  val sender = system.systemActorOf(Sender(), "sender")

  // ✅ WAIT for cluster & receptionist sync
  Thread.sleep(4000)

  sender ! Sender.Start

  println("✅ Sender started. Press ENTER to stop...")
  scala.io.StdIn.readLine()
  system.terminate()
}

