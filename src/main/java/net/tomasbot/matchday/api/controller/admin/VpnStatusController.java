package net.tomasbot.matchday.api.controller.admin;

import static net.tomasbot.matchday.config.StatusWebSocketConfigurer.BROKER_ROOT;

import lombok.Getter;
import lombok.Setter;
import net.tomasbot.matchday.model.VpnStatus;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Setter
@Getter
@Controller
public class VpnStatusController {

  public static final String RECEIVE_ENDPOINT = "/admin/vpn-status";
  public static final String VPN_STATUS_EMIT_ENDPOINT = BROKER_ROOT + "/admin/vpn-status";

  // state
  private VpnStatus vpnStatus;

  @MessageMapping(RECEIVE_ENDPOINT)
  @SendTo(VPN_STATUS_EMIT_ENDPOINT)
  public VpnStatus publishVpnStatus() {
    return this.getVpnStatus();
  }
}
