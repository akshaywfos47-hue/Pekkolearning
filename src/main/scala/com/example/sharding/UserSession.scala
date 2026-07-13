package com.example.sharding

import org.apache.pekko.actor.typed.*
import org.apache.pekko.actor.typed.scaladsl.*
import org.apache.pekko.cluster.sharding.typed.scaladsl.*

object UserSession {

  // 1️⃣ Protocol
  sealed trait Command
  case object Login extends Command
  case object Logout extends Command

  // 2️⃣ Entity Key
  val EntityKey: EntityTypeKey[Command] =
    EntityTypeKey[Command]("UserSession")

  // 3️⃣ Behavior
  def apply(userId: String): Behavior[Command] =
    Behaviors.setup { ctx =>
      ctx.log.info(s"🟢 UserSession started for userId = $userId")

      Behaviors.receiveMessage {
        case Login =>
          ctx.log.info(s"🔐 User $userId logged in")
          Behaviors.same

        case Logout =>
          ctx.log.info(s"🔒 User $userId logged out")
          Behaviors.same
      }
    }
}
