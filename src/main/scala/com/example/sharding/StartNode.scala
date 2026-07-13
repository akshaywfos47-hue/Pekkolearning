package com.example.sharding

import org.apache.pekko.actor.typed.*
import org.apache.pekko.actor.typed.scaladsl.*
import org.apache.pekko.cluster.sharding.typed.scaladsl.*

@main def startNode(): Unit = {

  val system = ActorSystem(Behaviors.empty, "ClusterSystem")

  val sharding = ClusterSharding(system)

  // Start Sharding
  sharding.init(
    Entity(UserSession.EntityKey) { entityContext =>
      UserSession(entityContext.entityId)
    }
  )

  println("🟢 Sharding node started. Press ENTER to stop.")
  scala.io.StdIn.readLine()
  system.terminate()
}
