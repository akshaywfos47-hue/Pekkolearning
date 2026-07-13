package com.example.sharding

import org.apache.pekko.actor.typed.*
import org.apache.pekko.actor.typed.scaladsl.*
import org.apache.pekko.cluster.sharding.typed.scaladsl.*

@main def runClient(): Unit = {

  val system = ActorSystem(Behaviors.empty, "ClusterSystem")
  val sharding = ClusterSharding(system)

  // Send message to entity user-101
  val ref101 = sharding.entityRefFor(UserSession.EntityKey, "user-101")

  ref101 ! UserSession.Login
  ref101 ! UserSession.Logout

  println("🟢 Client finished. Press ENTER to exit.")
  scala.io.StdIn.readLine()
  system.terminate()
}
