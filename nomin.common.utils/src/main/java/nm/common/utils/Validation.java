/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.beans.Transient;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 *
 * @author toog
 */
public class Validation implements Serializable {

	private static final String FIELD = "field";
	private Serializable value;
	private String text;

	private List<Msg> msgList = new ArrayList<>();
	private Map<String, Serializable> attrs = new HashMap<>();

	public Validation addMsgIf(boolean condition, String code, Serializable... args) {
		if (!condition) {
			return this;
		}

		Msg msg = addMsg(code);
		if (args != null) {
			for (int i = 0; i < args.length; i = i + 2) {
				msg.addParam((String) args[i], args[i + 1]);
			}
		}

		return this;
	}

	public void isNull(final Serializable... args) {
		for (int i = 0; i < args.length; i = i + 2) {
			final Object obj = args[i];
			final String msg = (String) args[i + 1];
			this.addMsgIf(obj == null, "v001", FIELD, msg);
			if (obj instanceof String) {
				this.addMsgIf("".equals(obj), "v001", FIELD, msg);
			}
		}
	}

	public Msg addMsg(String code) {
		Msg msg = new Msg(code);
		msgList.add(msg);
		return msg;
	}

	public Msg addMsg(String code, String key, Serializable value) {
		return addMsg(code).addParam(key, value);
	}

	public void toText(Map<String, String> rscMap) {
		for (Msg valMsg : msgList) {
			if (valMsg.getText() != null || !rscMap.containsKey(valMsg.getCode())) {
				continue;
			}

			String text = rscMap.get(valMsg.getCode());
			if (valMsg.params != null) {
				for (Map.Entry<String, Serializable> prm : valMsg.params.entrySet()) {
					String value = prm.getValue() != null ? prm.getValue().toString() : "";
					if (valMsg.isParamRsc != null && valMsg.isParamRsc.contains(prm.getKey())) {
						value = rscMap.get(value);
					}

					text = text.replace("{" + prm.getKey() + "}", value);
				}
			}

			valMsg.setText(text);
		}
	}

	@Override
	public String toString() {
		StringJoiner j = new StringJoiner(", ");
		for (Msg msg : msgList) {
			j.add(msg.code);
		}

		return j.toString();
	}

	@Transient
	public boolean isEmpty() {
		return msgList.isEmpty();
	}

	public List<Msg> getMsgList() {
		return msgList;
	}

	public void setMsgList(List<Msg> msgList) {
		this.msgList = msgList;
	}

	public Map<String, Serializable> getAttrs() {
		return attrs;
	}

	public void setAttrs(Map<String, Serializable> attrs) {
		this.attrs = attrs;
	}

	public Serializable getValue() {
		return value;
	}

	public void setValue(Serializable value) {
		this.value = value;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getStatus() {
		return msgList.isEmpty() ? "Success" : "Failed";
	}

	public static class Msg implements Serializable {

		private String code;
		private String text;
		private Map<String, Serializable> params;

		private transient Set<String> isParamRsc;

		public Msg(String code) {
			this.code = code;
		}

		public Msg addParam(String key, Serializable value) {
			return addParam(key, value, false);
		}

		public Msg addParam(String key, Serializable value, boolean isRsc) {
			if (params == null) {
				params = new HashMap<>();
			}

			params.put(key, value);

			if (isRsc) {
				if (isParamRsc == null) {
					isParamRsc = new HashSet<>();
				}

				isParamRsc.add(key);
			}

			return this;
		}

		public String getCode() {
			return code;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public Map<String, Serializable> getParams() {
			return params;
		}

		public void setParams(Map<String, Serializable> params) {
			this.params = params;
		}

		public String getText() {
			return text;
		}

		public void setText(String text) {
			this.text = text;
		}
	}
}
