package problem;

/** 알림 채널이 늘 때마다 이미 돌아가는 클래스를 고쳐야 하는 코드 */
public class OcpViolation {

    public enum Channel { SMS, EMAIL }

    public record Member(String name, Channel channel, String phone, String email) {}

    /** 실제로 보내는 곳. 예제에서는 보낸 내용을 모아 둔다 */
    public interface Gateway {
        void push(String address, String text);
    }

    public static class ReturnNotice {
        private final Gateway gateway;

        public ReturnNotice(Gateway gateway) {
            this.gateway = gateway;
        }

        public void send(Member member, String text) {
            switch (member.channel()) {
                case SMS -> gateway.push("sms:" + member.phone(), text);
                case EMAIL -> gateway.push("mail:" + member.email(), text);
            }
        }
    }
}
